-- =====================================================================
-- pgvector 벡터 저장소 스키마 / Vector Store Schema
-- KR: PubMed 논문의 임베딩 벡터 및 메타데이터 저장
-- EN: Store embedding vectors and metadata for PubMed articles
-- =====================================================================

-- =====================================================================
-- 1. VECTOR STORE TABLE
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_article_vectors (
    -- Primary Key
    id BIGSERIAL PRIMARY KEY,

    -- Foreign Key to pubmed_article
    pmid BIGINT NOT NULL UNIQUE,

    -- Embedding Vector (OpenAI text-embedding-3-small: 1536 dimensions)
    -- AWS Titan: 1024 or 1536 dimensions
    embedding vector(1536) NOT NULL,

    -- MeSH Terms for filtering (array of text)
    mesh_terms TEXT[] NOT NULL DEFAULT '{}',

    -- Metadata for search context
    title TEXT NOT NULL,
    abstract TEXT,

    -- Publication metadata
    pub_year INTEGER,
    pub_month INTEGER,
    journal_title VARCHAR(500),

    -- Language
    language VARCHAR(10),

    -- Embedding metadata
    embedding_model VARCHAR(100) NOT NULL,  -- 'openai-3-small' or 'aws-titan'
    embedding_created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Key Constraint
    CONSTRAINT fk_pubmed_article
        FOREIGN KEY (pmid)
        REFERENCES pubmed_article(pmid)
        ON DELETE CASCADE
);

-- =====================================================================
-- 2. INDEXES FOR PERFORMANCE
-- =====================================================================

-- Vector similarity search index (HNSW - Hierarchical Navigable Small World)
-- KR: 벡터 유사도 검색을 위한 HNSW 인덱스 (가장 빠른 근사 검색)
-- EN: HNSW index for fast approximate nearest neighbor search
CREATE INDEX idx_pubmed_vectors_embedding_hnsw
ON pubmed_article_vectors
USING hnsw (embedding vector_cosine_ops)
WITH (m = 16, ef_construction = 64);

-- Alternative: IVFFlat index (less memory, slightly slower)
-- Uncomment if HNSW uses too much memory
-- CREATE INDEX idx_pubmed_vectors_embedding_ivfflat
-- ON pubmed_article_vectors
-- USING ivfflat (embedding vector_cosine_ops)
-- WITH (lists = 1000);

-- GIN index for MeSH term filtering
-- KR: MeSH Term 배열 검색을 위한 GIN 인덱스
-- EN: GIN index for fast array element search
CREATE INDEX idx_pubmed_vectors_mesh_terms
ON pubmed_article_vectors
USING GIN (mesh_terms);

-- B-tree indexes for common filters
CREATE INDEX idx_pubmed_vectors_pub_year
ON pubmed_article_vectors(pub_year);

CREATE INDEX idx_pubmed_vectors_language
ON pubmed_article_vectors(language);

CREATE INDEX idx_pubmed_vectors_embedding_model
ON pubmed_article_vectors(embedding_model);

CREATE INDEX idx_pubmed_vectors_created_at
ON pubmed_article_vectors(created_at);

-- =====================================================================
-- 3. TRIGGER FOR AUTO-UPDATE TIMESTAMP
-- =====================================================================

-- Updated_at 자동 갱신 함수 / Auto-update timestamp function
CREATE OR REPLACE FUNCTION update_pubmed_vector_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger 생성 / Create trigger
CREATE TRIGGER trigger_update_pubmed_vector_timestamp
BEFORE UPDATE ON pubmed_article_vectors
FOR EACH ROW
EXECUTE FUNCTION update_pubmed_vector_updated_at();

-- =====================================================================
-- 4. HELPER FUNCTIONS
-- =====================================================================

-- MeSH Term 검색 헬퍼 함수 / MeSH term search helper function
CREATE OR REPLACE FUNCTION has_mesh_term(
    mesh_terms_array TEXT[],
    search_term TEXT
) RETURNS BOOLEAN AS $$
BEGIN
    RETURN search_term = ANY(mesh_terms_array);
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- 복수 MeSH Term 검색 함수 / Multiple MeSH terms search function
CREATE OR REPLACE FUNCTION has_any_mesh_terms(
    mesh_terms_array TEXT[],
    search_terms TEXT[]
) RETURNS BOOLEAN AS $$
BEGIN
    RETURN mesh_terms_array && search_terms;  -- Array overlap operator
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- =====================================================================
-- 5. STATISTICS
-- =====================================================================

-- 통계 정보 수집 / Collect statistics for query optimizer
ANALYZE pubmed_article_vectors;

-- =====================================================================
-- 6. COMMENTS
-- =====================================================================

COMMENT ON TABLE pubmed_article_vectors IS 'PubMed 논문의 임베딩 벡터 및 검색 메타데이터 저장 / Store embedding vectors and search metadata for PubMed articles';
COMMENT ON COLUMN pubmed_article_vectors.embedding IS '1536차원 벡터 (OpenAI text-embedding-3-small or AWS Titan) / 1536-dimensional embedding vector';
COMMENT ON COLUMN pubmed_article_vectors.mesh_terms IS 'MeSH 용어 배열 (필터링용) / Array of MeSH terms for filtering';
COMMENT ON COLUMN pubmed_article_vectors.embedding_model IS '사용된 임베딩 모델 / Embedding model used (openai-3-small, aws-titan-v1, etc.)';
