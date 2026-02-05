-- =====================================================================
-- pgvector 확장 설치 / Install pgvector extension
-- KR: PostgreSQL에서 벡터 검색을 위한 pgvector 확장 활성화
-- EN: Enable pgvector extension for vector search in PostgreSQL
-- =====================================================================

-- pgvector 확장 생성 / Create pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- 확장 버전 확인 / Check extension version
SELECT extname, extversion FROM pg_extension WHERE extname = 'vector';
