-- =====================================================================
-- Enable pgvector Extension / pgvector 확장 기능 활성화
-- KR: PostgreSQL에 pgvector 확장 기능을 활성화하여 벡터 데이터 타입 사용 가능하게 함
-- EN: Enable pgvector extension to use vector data type in PostgreSQL
-- =====================================================================

CREATE EXTENSION IF NOT EXISTS vector;

-- =====================================================================
-- VERIFICATION / 확인
-- =====================================================================

-- 설치된 extension 확인 / Verify installed extension
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_extension WHERE extname = 'vector'
    ) THEN
        RAISE EXCEPTION 'pgvector extension is not installed. Please install it first.';
    END IF;
END $$;

COMMENT ON EXTENSION vector IS 'pgvector: vector data type and similarity search operations';
