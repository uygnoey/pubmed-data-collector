-- =====================================================================
-- PubMed DTD 2025-01-01 기준 완전한 스키마
-- KR: PubMed XML DTD의 모든 요소를 손실 없이 저장
-- EN: Complete schema based on PubMed DTD 2025-01-01
-- =====================================================================

-- =====================================================================
-- 1. CORE ARTICLE TABLE (MedlineCitation + Article)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_article (
    -- Primary Key
    pmid BIGINT PRIMARY KEY,
    pmid_version INTEGER DEFAULT 1,

    -- MedlineCitation attributes
    citation_owner VARCHAR(20),                  -- NLM, NASA, PIP, KIE, HSR, HMD, NOTNLM
    citation_status VARCHAR(50) NOT NULL,        -- Completed, In-Process, PubMed-not-MEDLINE, In-Data-Review, Publisher, MEDLINE, OLDMEDLINE
    version_id VARCHAR(50),
    version_date VARCHAR(50),
    indexing_method VARCHAR(100),

    -- Article attributes
    pub_model VARCHAR(50) NOT NULL,              -- Print, Print-Electronic, Electronic, Electronic-Print, Electronic-eCollection

    -- Article Core Fields
    article_title TEXT NOT NULL,
    vernacular_title TEXT,

    -- Abstract
    abstract_text TEXT,
    abstract_copyright TEXT,

    -- Pagination
    start_page VARCHAR(50),
    end_page VARCHAR(50),
    medline_pgn VARCHAR(200),

    -- Language (primary language, others in separate table)
    primary_language VARCHAR(10),

    -- Dates from MedlineCitation
    date_completed DATE,
    date_completed_year INTEGER,
    date_completed_month INTEGER,
    date_completed_day INTEGER,

    date_revised DATE,
    date_revised_year INTEGER,
    date_revised_month INTEGER,
    date_revised_day INTEGER,

    -- Journal Information
    journal_issn VARCHAR(20),
    journal_issn_type VARCHAR(20),               -- Electronic, Print
    journal_title VARCHAR(500),
    journal_iso_abbreviation VARCHAR(200),
    journal_cited_medium VARCHAR(20),            -- Internet, Print

    -- JournalIssue
    journal_volume VARCHAR(100),
    journal_issue VARCHAR(100),
    journal_pub_date DATE,
    journal_pub_year INTEGER,
    journal_pub_month INTEGER,
    journal_pub_day INTEGER,
    journal_pub_season VARCHAR(50),
    journal_medline_date VARCHAR(100),           -- For non-standard dates

    -- MedlineJournalInfo
    country VARCHAR(100),
    medline_ta VARCHAR(500),
    nlm_unique_id VARCHAR(50),
    issn_linking VARCHAR(20),

    -- Reference Count
    number_of_references INTEGER,

    -- COI Statement
    coi_statement TEXT,

    -- Timestamps
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT check_citation_status CHECK (
        citation_status IN ('Completed', 'In-Process', 'PubMed-not-MEDLINE',
                           'In-Data-Review', 'Publisher', 'MEDLINE', 'OLDMEDLINE')
    ),
    CONSTRAINT check_pub_model CHECK (
        pub_model IN ('Print', 'Print-Electronic', 'Electronic',
                     'Electronic-Print', 'Electronic-eCollection')
    )
);

-- =====================================================================
-- 2. STRUCTURED ABSTRACT SECTIONS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_abstract_section (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    label VARCHAR(200),
    nlm_category VARCHAR(20),                    -- BACKGROUND, OBJECTIVE, METHODS, RESULTS, CONCLUSIONS, UNASSIGNED
    section_text TEXT,
    section_order INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_abstract_section UNIQUE (pmid, section_order)
);

-- =====================================================================
-- 3. ARTICLE LANGUAGES (multiple languages possible)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_article_language (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    language VARCHAR(10) NOT NULL,
    language_order INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_language UNIQUE (pmid, language_order)
);

-- =====================================================================
-- 4. ARTICLE DATES (ArticleDate - electronic publication dates)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_article_date (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    date_type VARCHAR(20) DEFAULT 'Electronic',
    pub_year INTEGER NOT NULL,
    pub_month INTEGER NOT NULL,
    pub_day INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 5. ELOCATION IDS (Electronic Location Identifiers)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_elocation_id (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    eid_type VARCHAR(20) NOT NULL,               -- doi, pii
    valid_yn BOOLEAN DEFAULT TRUE,
    elocation_id VARCHAR(200) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 6. ARTICLE IDS (ArticleIdList from PubmedData)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_article_id (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    id_type VARCHAR(20) NOT NULL,                -- doi, pii, pmcpid, pmpid, pmc, mid, sici, pubmed, medline, pmcid, pmcbook, bookaccession
    article_id VARCHAR(200) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_article_id UNIQUE (pmid, id_type, article_id)
);

-- =====================================================================
-- 7. AUTHORS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_author (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,

    -- Name components
    last_name VARCHAR(200),
    fore_name VARCHAR(200),
    first_name VARCHAR(200),
    middle_name VARCHAR(200),
    initials VARCHAR(50),
    suffix VARCHAR(50),
    collective_name VARCHAR(500),                -- For group authors

    -- Attributes
    valid_yn BOOLEAN DEFAULT TRUE,
    equal_contrib BOOLEAN,

    -- Order
    author_order INTEGER NOT NULL,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_author_order UNIQUE (pmid, author_order)
);

-- =====================================================================
-- 8. AUTHOR IDENTIFIERS (ORCID, etc)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_author_identifier (
    id BIGSERIAL PRIMARY KEY,
    author_id BIGINT NOT NULL REFERENCES pubmed_author(id) ON DELETE CASCADE,
    source VARCHAR(100) NOT NULL,
    identifier VARCHAR(200) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 9. AUTHOR AFFILIATIONS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_author_affiliation (
    id BIGSERIAL PRIMARY KEY,
    author_id BIGINT NOT NULL REFERENCES pubmed_author(id) ON DELETE CASCADE,
    affiliation TEXT NOT NULL,
    affiliation_order INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_affiliation_order UNIQUE (author_id, affiliation_order)
);

-- =====================================================================
-- 10. AFFILIATION IDENTIFIERS (ROR, GRID, etc)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_affiliation_identifier (
    id BIGSERIAL PRIMARY KEY,
    affiliation_id BIGINT NOT NULL REFERENCES pubmed_author_affiliation(id) ON DELETE CASCADE,
    source VARCHAR(100) NOT NULL,
    identifier VARCHAR(200) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 11. INVESTIGATORS (separate from authors)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_investigator (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    last_name VARCHAR(200),
    fore_name VARCHAR(200),
    initials VARCHAR(50),
    suffix VARCHAR(50),
    valid_yn BOOLEAN DEFAULT TRUE,
    investigator_order INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_investigator_order UNIQUE (pmid, investigator_order)
);

-- =====================================================================
-- 12. INVESTIGATOR IDENTIFIERS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_investigator_identifier (
    id BIGSERIAL PRIMARY KEY,
    investigator_id BIGINT NOT NULL REFERENCES pubmed_investigator(id) ON DELETE CASCADE,
    source VARCHAR(100) NOT NULL,
    identifier VARCHAR(200) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 13. INVESTIGATOR AFFILIATIONS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_investigator_affiliation (
    id BIGSERIAL PRIMARY KEY,
    investigator_id BIGINT NOT NULL REFERENCES pubmed_investigator(id) ON DELETE CASCADE,
    affiliation TEXT NOT NULL,
    affiliation_order INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_investigator_affiliation UNIQUE (investigator_id, affiliation_order)
);

-- =====================================================================
-- 14. MESH HEADINGS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_mesh_heading (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    descriptor_name VARCHAR(500) NOT NULL,
    descriptor_ui VARCHAR(50) NOT NULL,
    descriptor_major_yn BOOLEAN DEFAULT FALSE,
    descriptor_auto_hm BOOLEAN,                  -- NEW in 2024-08-28
    descriptor_type VARCHAR(50),                 -- Geographic
    mesh_order INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_mesh_order UNIQUE (pmid, mesh_order)
);

-- =====================================================================
-- 15. MESH QUALIFIERS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_mesh_qualifier (
    id BIGSERIAL PRIMARY KEY,
    mesh_heading_id BIGINT NOT NULL REFERENCES pubmed_mesh_heading(id) ON DELETE CASCADE,
    qualifier_name VARCHAR(500) NOT NULL,
    qualifier_ui VARCHAR(50) NOT NULL,
    major_yn BOOLEAN DEFAULT FALSE,
    auto_hm BOOLEAN,                             -- NEW in 2024-08-28
    qualifier_order INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_qualifier_order UNIQUE (mesh_heading_id, qualifier_order)
);

-- =====================================================================
-- 16. SUPPLEMENTAL MESH (SupplMeshList)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_supplemental_mesh (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    suppl_mesh_name VARCHAR(500) NOT NULL,
    suppl_mesh_type VARCHAR(50) NOT NULL,        -- Disease, Protocol, Organism, Anatomy, Population
    ui VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT check_suppl_mesh_type CHECK (
        suppl_mesh_type IN ('Disease', 'Protocol', 'Organism', 'Anatomy', 'Population')
    )
);

-- =====================================================================
-- 17. KEYWORDS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_keyword (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    keyword VARCHAR(500) NOT NULL,
    major_topic_yn BOOLEAN DEFAULT FALSE,
    owner VARCHAR(20),                           -- NLM, NLM-AUTO, NASA, PIP, KIE, NOTNLM, HHS
    keyword_order INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_keyword_order UNIQUE (pmid, keyword_order)
);

-- =====================================================================
-- 18. PUBLICATION TYPES
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_publication_type (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    publication_type VARCHAR(200) NOT NULL,
    ui VARCHAR(50) NOT NULL,
    pub_type_order INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_pubtype_order UNIQUE (pmid, pub_type_order)
);

-- =====================================================================
-- 19. CITATION SUBSETS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_citation_subset (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    citation_subset VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 20. GRANTS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_grant (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    grant_id VARCHAR(200),
    acronym VARCHAR(50),
    agency VARCHAR(500),
    country VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 21. CHEMICALS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_chemical (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    registry_number VARCHAR(100) NOT NULL,
    name_of_substance VARCHAR(500) NOT NULL,
    ui VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 22. DATA BANKS (Database accession numbers)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_databank (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    databank_name VARCHAR(200) NOT NULL,
    complete_yn BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 23. DATABANK ACCESSION NUMBERS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_databank_accession (
    id BIGSERIAL PRIMARY KEY,
    databank_id BIGINT NOT NULL REFERENCES pubmed_databank(id) ON DELETE CASCADE,
    accession_number VARCHAR(200) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 24. OTHER ABSTRACTS (다른 언어/타입 초록)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_other_abstract (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    abstract_type VARCHAR(50) NOT NULL,          -- AAMC, AIDS, KIE, PIP, NASA, Publisher, plain-language-summary
    abstract_language VARCHAR(10) DEFAULT 'eng',
    abstract_text TEXT,
    copyright_information TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 25. OTHER ABSTRACT SECTIONS (structured)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_other_abstract_section (
    id BIGSERIAL PRIMARY KEY,
    other_abstract_id BIGINT NOT NULL REFERENCES pubmed_other_abstract(id) ON DELETE CASCADE,
    label VARCHAR(200),
    nlm_category VARCHAR(20),
    section_text TEXT,
    section_order INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_other_abstract_section UNIQUE (other_abstract_id, section_order)
);

-- =====================================================================
-- 26. COMMENTS AND CORRECTIONS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_comments_corrections (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    ref_type VARCHAR(100) NOT NULL,              -- AssociatedDataset, CommentIn, ErratumIn, RetractionIn, etc.
    ref_source TEXT NOT NULL,
    ref_pmid BIGINT,
    note TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT check_ref_type CHECK (
        ref_type IN ('AssociatedDataset', 'AssociatedPublication',
                    'CommentIn', 'CommentOn',
                    'CorrectedandRepublishedIn', 'CorrectedandRepublishedFrom',
                    'ErratumIn', 'ErratumFor',
                    'ExpressionOfConcernIn', 'ExpressionOfConcernFor',
                    'RepublishedIn', 'RepublishedFrom',
                    'RetractedandRepublishedIn', 'RetractedandRepublishedFrom',
                    'RetractionIn', 'RetractionOf',
                    'UpdateIn', 'UpdateOf',
                    'SummaryForPatientsIn', 'OriginalReportIn',
                    'ReprintIn', 'ReprintOf', 'Cites')
    )
);

-- =====================================================================
-- 27. GENE SYMBOLS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_gene_symbol (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    gene_symbol VARCHAR(200) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 28. PERSONAL NAME SUBJECTS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_personal_name_subject (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    last_name VARCHAR(200),
    fore_name VARCHAR(200),
    initials VARCHAR(50),
    suffix VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 29. OTHER IDS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_other_id (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    source VARCHAR(20) NOT NULL,                 -- NASA, KIE, PIP, POP, ARPL, CPC, IND, CPFH, CLML, NRCBL, NLM, QCIM
    other_id VARCHAR(200) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT check_other_id_source CHECK (
        source IN ('NASA', 'KIE', 'PIP', 'POP', 'ARPL', 'CPC', 'IND',
                  'CPFH', 'CLML', 'NRCBL', 'NLM', 'QCIM')
    )
);

-- =====================================================================
-- 30. SPACE FLIGHT MISSIONS (NASA data)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_space_flight_mission (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    space_flight_mission VARCHAR(200) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 31. GENERAL NOTES
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_general_note (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    owner VARCHAR(20),                           -- NLM, NASA, PIP, KIE, HSR, HMD
    note_text TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 32. PUBMED HISTORY (PubMedPubDate from PubmedData)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_pub_date_history (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    pub_status VARCHAR(50) NOT NULL,             -- received, accepted, epublish, ppublish, revised, etc.
    pub_year INTEGER NOT NULL,
    pub_month INTEGER NOT NULL,
    pub_day INTEGER NOT NULL,
    pub_hour INTEGER,
    pub_minute INTEGER,
    pub_second INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT check_pub_status CHECK (
        pub_status IN ('received', 'accepted', 'epublish', 'ppublish', 'revised',
                      'aheadofprint', 'retracted', 'ecollection', 'pmc', 'pmcr',
                      'pubmed', 'pubmedr', 'premedline', 'medline', 'medliner',
                      'entrez', 'pmc-release')
    )
);

-- =====================================================================
-- 33. PUBLICATION STATUS (from PubmedData)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_publication_status (
    pmid BIGINT PRIMARY KEY REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    publication_status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 34. REFERENCES (ReferenceList from PubmedData)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_reference (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    citation TEXT NOT NULL,
    reference_order INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT unique_reference_order UNIQUE (pmid, reference_order)
);

-- =====================================================================
-- 35. REFERENCE ARTICLE IDS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_reference_article_id (
    id BIGSERIAL PRIMARY KEY,
    reference_id BIGINT NOT NULL REFERENCES pubmed_reference(id) ON DELETE CASCADE,
    id_type VARCHAR(20) NOT NULL,
    article_id VARCHAR(200) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 36. OBJECTS (ObjectList from PubmedData)
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_object (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT NOT NULL REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    object_type VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 37. OBJECT PARAMETERS
-- =====================================================================
CREATE TABLE IF NOT EXISTS pubmed_object_param (
    id BIGSERIAL PRIMARY KEY,
    object_id BIGINT NOT NULL REFERENCES pubmed_object(id) ON DELETE CASCADE,
    param_name VARCHAR(200) NOT NULL,
    param_value TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- 38. BATCH EXECUTION HISTORY
-- =====================================================================
CREATE TABLE IF NOT EXISTS batch_execution_history (
    id BIGSERIAL PRIMARY KEY,
    batch_type VARCHAR(50) NOT NULL,             -- BASELINE, UPDATE, PMC
    file_name VARCHAR(500) NOT NULL,
    file_path TEXT,
    file_size_bytes BIGINT,

    -- Execution Info
    total_records INTEGER DEFAULT 0,
    success_records INTEGER DEFAULT 0,
    failed_records INTEGER DEFAULT 0,
    skipped_records INTEGER DEFAULT 0,

    -- Timing
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    duration_seconds INTEGER,

    -- Status
    status VARCHAR(50) NOT NULL,                 -- RUNNING, SUCCESS, FAILED, PARTIAL
    error_message TEXT,
    error_stack_trace TEXT,

    -- Metadata
    spring_batch_job_execution_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT check_batch_status CHECK (status IN ('RUNNING', 'SUCCESS', 'FAILED', 'PARTIAL'))
);

-- =====================================================================
-- INDEXES FOR PERFORMANCE
-- =====================================================================

-- Article indexes
CREATE INDEX idx_article_pmid ON pubmed_article(pmid);
CREATE INDEX idx_article_status ON pubmed_article(citation_status);
CREATE INDEX idx_article_owner ON pubmed_article(citation_owner);
CREATE INDEX idx_article_journal_year ON pubmed_article(journal_pub_year);
CREATE INDEX idx_article_journal_title ON pubmed_article(journal_title);
CREATE INDEX idx_article_medline_ta ON pubmed_article(medline_ta);
CREATE INDEX idx_article_nlm_id ON pubmed_article(nlm_unique_id);
CREATE INDEX idx_article_date_completed ON pubmed_article(date_completed);
CREATE INDEX idx_article_date_revised ON pubmed_article(date_revised);

-- Article ID indexes
CREATE INDEX idx_article_id_pmid ON pubmed_article_id(pmid);
CREATE INDEX idx_article_id_type ON pubmed_article_id(id_type, article_id);

-- ELocation ID indexes
CREATE INDEX idx_elocation_pmid ON pubmed_elocation_id(pmid);
CREATE INDEX idx_elocation_type ON pubmed_elocation_id(eid_type, elocation_id);

-- Author indexes
CREATE INDEX idx_author_pmid ON pubmed_author(pmid);
CREATE INDEX idx_author_name ON pubmed_author(last_name, fore_name);
CREATE INDEX idx_author_collective ON pubmed_author(collective_name) WHERE collective_name IS NOT NULL;

-- Author identifier indexes
CREATE INDEX idx_author_ident_author ON pubmed_author_identifier(author_id);
CREATE INDEX idx_author_ident_value ON pubmed_author_identifier(source, identifier);

-- MeSH indexes
CREATE INDEX idx_mesh_pmid ON pubmed_mesh_heading(pmid);
CREATE INDEX idx_mesh_descriptor ON pubmed_mesh_heading(descriptor_name);
CREATE INDEX idx_mesh_descriptor_ui ON pubmed_mesh_heading(descriptor_ui);
CREATE INDEX idx_mesh_major ON pubmed_mesh_heading(descriptor_major_yn) WHERE descriptor_major_yn = TRUE;

-- Keyword indexes
CREATE INDEX idx_keyword_pmid ON pubmed_keyword(pmid);
CREATE INDEX idx_keyword_text ON pubmed_keyword(keyword);
CREATE INDEX idx_keyword_owner ON pubmed_keyword(owner);

-- Publication type indexes
CREATE INDEX idx_pubtype_pmid ON pubmed_publication_type(pmid);
CREATE INDEX idx_pubtype_type ON pubmed_publication_type(publication_type);

-- Grant indexes
CREATE INDEX idx_grant_pmid ON pubmed_grant(pmid);
CREATE INDEX idx_grant_agency ON pubmed_grant(agency);
CREATE INDEX idx_grant_id ON pubmed_grant(grant_id) WHERE grant_id IS NOT NULL;

-- Chemical indexes
CREATE INDEX idx_chemical_pmid ON pubmed_chemical(pmid);
CREATE INDEX idx_chemical_name ON pubmed_chemical(name_of_substance);
CREATE INDEX idx_chemical_registry ON pubmed_chemical(registry_number);

-- Comments/Corrections indexes
CREATE INDEX idx_comments_pmid ON pubmed_comments_corrections(pmid);
CREATE INDEX idx_comments_type ON pubmed_comments_corrections(ref_type);
CREATE INDEX idx_comments_ref_pmid ON pubmed_comments_corrections(ref_pmid) WHERE ref_pmid IS NOT NULL;

-- History indexes
CREATE INDEX idx_history_pmid ON pubmed_pub_date_history(pmid);
CREATE INDEX idx_history_status ON pubmed_pub_date_history(pub_status);

-- Batch history indexes
CREATE INDEX idx_batch_type ON batch_execution_history(batch_type);
CREATE INDEX idx_batch_status ON batch_execution_history(status);
CREATE INDEX idx_batch_start_time ON batch_execution_history(start_time);
CREATE INDEX idx_batch_file_name ON batch_execution_history(file_name);

-- =====================================================================
-- TRIGGERS
-- =====================================================================

CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_article_updated_at
    BEFORE UPDATE ON pubmed_article
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_batch_history_updated_at
    BEFORE UPDATE ON batch_execution_history
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- =====================================================================
-- TABLE COMMENTS
-- =====================================================================

COMMENT ON TABLE pubmed_article IS 'PubMed 핵심 Article 정보 (MedlineCitation + Article) / Core PubMed article (MedlineCitation + Article)';
COMMENT ON TABLE pubmed_abstract_section IS '구조화된 초록 섹션 / Structured abstract sections';
COMMENT ON TABLE pubmed_article_language IS '논문 언어 목록 / Article languages';
COMMENT ON TABLE pubmed_article_date IS '전자출판 날짜 / Electronic publication dates (ArticleDate)';
COMMENT ON TABLE pubmed_elocation_id IS '전자 위치 식별자 (DOI, PII) / Electronic location identifiers';
COMMENT ON TABLE pubmed_article_id IS 'Article ID 목록 (PubmedData) / Article identifier list';
COMMENT ON TABLE pubmed_author IS '저자 정보 / Authors';
COMMENT ON TABLE pubmed_author_identifier IS '저자 식별자 (ORCID 등) / Author identifiers';
COMMENT ON TABLE pubmed_author_affiliation IS '저자 소속 / Author affiliations';
COMMENT ON TABLE pubmed_affiliation_identifier IS '소속 식별자 (ROR, GRID 등) / Affiliation identifiers';
COMMENT ON TABLE pubmed_investigator IS '연구자 (저자와 별도) / Investigators';
COMMENT ON TABLE pubmed_mesh_heading IS 'MeSH 주제어 / MeSH headings';
COMMENT ON TABLE pubmed_mesh_qualifier IS 'MeSH 한정어 / MeSH qualifiers';
COMMENT ON TABLE pubmed_supplemental_mesh IS '보충 MeSH / Supplemental MeSH';
COMMENT ON TABLE pubmed_keyword IS '키워드 / Keywords';
COMMENT ON TABLE pubmed_publication_type IS '출판 유형 / Publication types';
COMMENT ON TABLE pubmed_citation_subset IS '인용 분류 / Citation subsets';
COMMENT ON TABLE pubmed_grant IS '연구비 정보 / Grants';
COMMENT ON TABLE pubmed_chemical IS '화학물질 / Chemicals';
COMMENT ON TABLE pubmed_databank IS '데이터뱅크 / Data banks';
COMMENT ON TABLE pubmed_databank_accession IS '데이터뱅크 등록번호 / Data bank accession numbers';
COMMENT ON TABLE pubmed_other_abstract IS '기타 초록 (다른 언어/타입) / Other abstracts';
COMMENT ON TABLE pubmed_comments_corrections IS '정오표 및 코멘트 / Comments and corrections';
COMMENT ON TABLE pubmed_gene_symbol IS '유전자 심볼 / Gene symbols';
COMMENT ON TABLE pubmed_personal_name_subject IS '인명 주제어 / Personal name subjects';
COMMENT ON TABLE pubmed_other_id IS '기타 ID / Other identifiers';
COMMENT ON TABLE pubmed_space_flight_mission IS '우주비행 미션 (NASA) / Space flight missions';
COMMENT ON TABLE pubmed_general_note IS '일반 노트 / General notes';
COMMENT ON TABLE pubmed_pub_date_history IS 'PubMed 날짜 이력 / PubMed publication date history';
COMMENT ON TABLE pubmed_publication_status IS '출판 상태 / Publication status';
COMMENT ON TABLE pubmed_reference IS '참고문헌 / References';
COMMENT ON TABLE pubmed_object IS '객체 목록 / Objects';
COMMENT ON TABLE batch_execution_history IS '배치 실행 이력 / Batch execution history';

-- =====================================================================
-- FOREIGN KEY CONSTRAINTS
-- KR: 테이블 간 참조 무결성 제약조건
-- EN: Foreign key constraints for referential integrity
-- =====================================================================

-- Abstract Section -> Article
ALTER TABLE pubmed_abstract_section
    ADD CONSTRAINT fk_abstract_section_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Article Date -> Article
ALTER TABLE pubmed_article_date
    ADD CONSTRAINT fk_article_date_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Article ID -> Article
ALTER TABLE pubmed_article_id
    ADD CONSTRAINT fk_article_id_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Article Language -> Article
ALTER TABLE pubmed_article_language
    ADD CONSTRAINT fk_article_language_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Author -> Article
ALTER TABLE pubmed_author
    ADD CONSTRAINT fk_author_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Author Affiliation -> Author
ALTER TABLE pubmed_author_affiliation
    ADD CONSTRAINT fk_author_affiliation_author
    FOREIGN KEY (author_id) REFERENCES pubmed_author(id) ON DELETE CASCADE;

-- Author Identifier -> Author
ALTER TABLE pubmed_author_identifier
    ADD CONSTRAINT fk_author_identifier_author
    FOREIGN KEY (author_id) REFERENCES pubmed_author(id) ON DELETE CASCADE;

-- Affiliation Identifier -> Author Affiliation
ALTER TABLE pubmed_affiliation_identifier
    ADD CONSTRAINT fk_affiliation_identifier_affiliation
    FOREIGN KEY (affiliation_id) REFERENCES pubmed_author_affiliation(id) ON DELETE CASCADE;

-- Chemical -> Article
ALTER TABLE pubmed_chemical
    ADD CONSTRAINT fk_chemical_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Grant -> Article
ALTER TABLE pubmed_grant
    ADD CONSTRAINT fk_grant_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Keyword -> Article
ALTER TABLE pubmed_keyword
    ADD CONSTRAINT fk_keyword_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- MeSH Heading -> Article
ALTER TABLE pubmed_mesh_heading
    ADD CONSTRAINT fk_mesh_heading_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- MeSH Qualifier -> MeSH Heading
ALTER TABLE pubmed_mesh_qualifier
    ADD CONSTRAINT fk_mesh_qualifier_mesh_heading
    FOREIGN KEY (mesh_heading_id) REFERENCES pubmed_mesh_heading(id) ON DELETE CASCADE;

-- Publication Type -> Article
ALTER TABLE pubmed_publication_type
    ADD CONSTRAINT fk_publication_type_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Reference -> Article
ALTER TABLE pubmed_reference
    ADD CONSTRAINT fk_reference_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Reference Article ID -> Reference
ALTER TABLE pubmed_reference_article_id
    ADD CONSTRAINT fk_reference_article_id_reference
    FOREIGN KEY (reference_id) REFERENCES pubmed_reference(id) ON DELETE CASCADE;

-- Elocation ID -> Article
ALTER TABLE pubmed_elocation_id
    ADD CONSTRAINT fk_elocation_id_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Citation Subset -> Article
ALTER TABLE pubmed_citation_subset
    ADD CONSTRAINT fk_citation_subset_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Comments Corrections -> Article
ALTER TABLE pubmed_comments_corrections
    ADD CONSTRAINT fk_comments_corrections_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Databank -> Article
ALTER TABLE pubmed_databank
    ADD CONSTRAINT fk_databank_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Databank Accession -> Databank
ALTER TABLE pubmed_databank_accession
    ADD CONSTRAINT fk_databank_accession_databank
    FOREIGN KEY (databank_id) REFERENCES pubmed_databank(id) ON DELETE CASCADE;

-- Gene Symbol -> Article
ALTER TABLE pubmed_gene_symbol
    ADD CONSTRAINT fk_gene_symbol_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- General Note -> Article
ALTER TABLE pubmed_general_note
    ADD CONSTRAINT fk_general_note_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Investigator -> Article
ALTER TABLE pubmed_investigator
    ADD CONSTRAINT fk_investigator_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Investigator Affiliation -> Investigator
ALTER TABLE pubmed_investigator_affiliation
    ADD CONSTRAINT fk_investigator_affiliation_investigator
    FOREIGN KEY (investigator_id) REFERENCES pubmed_investigator(id) ON DELETE CASCADE;

-- Investigator Identifier -> Investigator
ALTER TABLE pubmed_investigator_identifier
    ADD CONSTRAINT fk_investigator_identifier_investigator
    FOREIGN KEY (investigator_id) REFERENCES pubmed_investigator(id) ON DELETE CASCADE;

-- Object -> Article
ALTER TABLE pubmed_object
    ADD CONSTRAINT fk_object_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Object Param -> Object
ALTER TABLE pubmed_object_param
    ADD CONSTRAINT fk_object_param_object
    FOREIGN KEY (object_id) REFERENCES pubmed_object(id) ON DELETE CASCADE;

-- Other Abstract -> Article
ALTER TABLE pubmed_other_abstract
    ADD CONSTRAINT fk_other_abstract_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Other Abstract Section -> Other Abstract
ALTER TABLE pubmed_other_abstract_section
    ADD CONSTRAINT fk_other_abstract_section_other_abstract
    FOREIGN KEY (other_abstract_id) REFERENCES pubmed_other_abstract(id) ON DELETE CASCADE;

-- Other ID -> Article
ALTER TABLE pubmed_other_id
    ADD CONSTRAINT fk_other_id_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Personal Name Subject -> Article
ALTER TABLE pubmed_personal_name_subject
    ADD CONSTRAINT fk_personal_name_subject_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Pub Date History -> Article
ALTER TABLE pubmed_pub_date_history
    ADD CONSTRAINT fk_pub_date_history_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Publication Status -> Article
ALTER TABLE pubmed_publication_status
    ADD CONSTRAINT fk_publication_status_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Space Flight Mission -> Article
ALTER TABLE pubmed_space_flight_mission
    ADD CONSTRAINT fk_space_flight_mission_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

-- Supplemental MeSH -> Article
ALTER TABLE pubmed_supplemental_mesh
    ADD CONSTRAINT fk_supplemental_mesh_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;
