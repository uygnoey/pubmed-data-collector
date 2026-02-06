# PubMed Data Collector

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.7-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![pgvector](https://img.shields.io/badge/pgvector-PostgreSQL-blue.svg)](https://github.com/pgvector/pgvector)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

**NCBI PubMed 데이터를 FTP에서 다운로드하여 PostgreSQL에 저장하고 벡터 검색을 지원하는 Spring Batch 파이프라인**

---

## 🎯 프로젝트 개요

이 프로젝트는 NCBI PubMed FTP 서버에서 바이오메디컬 논문 메타데이터를 자동으로 수집하여 PostgreSQL에 저장하는 Spring Batch 파이프라인입니다.

### 구현 완료된 기능

✅ **완전한 데이터 모델**: PubMed DTD 2025-01-01 기준 38개 엔티티 타입 100% 구현
✅ **자동 FTP 다운로드**: NCBI FTP 서버에서 Update/Baseline 파일 자동 다운로드 및 압축 해제
✅ **Spring Batch 파이프라인**: 다운로드 → 파싱 → 저장 → 벡터화 → 정리 (4단계)
✅ **XML 파싱**: pubmed-parser 라이브러리 기반 38개 엔티티 파싱 (에러 skip & continue)
✅ **프로덕션 레디**: 트랜잭션 관리, 배치 insert 최적화, FK 제약조건
✅ **벡터 검색 인프라**: pgvector 테이블 및 HNSW 인덱스 구축 (1536차원)
✅ **실제 벡터화**: OpenAI/AWS Titan 통합 완료 (Mock 모드 지원)
✅ **REST API**: 논문 조회, 검색, 벡터 유사도 검색 API 완전 구현
✅ **MeSH Term 필터링**: 키워드 및 MeSH 기반 검색 지원
✅ **Swagger/OpenAPI**: 전체 API 문서화 완료 (http://localhost:8080/swagger-ui.html)
✅ **에러 핸들링**: XML 파싱 실패 시 skip, FTP 재시도 로직 (exponential backoff)
✅ **Baseline Job**: 전체 데이터 수집 배치 작업 구현

---

## 🏗️ 아키텍처

### Spring Batch 파이프라인

```
NCBI FTP Server (ftp.ncbi.nlm.nih.gov)
        ↓
[pubmedUpdateJob - Spring Batch]

Step 1: downloadUpdateFilesStep
  └─ FtpDownloadTasklet
     └─ FTP 연결 및 파일 다운로드
     └─ 자동 압축 해제 (.gz)

Step 2: processUpdateFilesStep (chunk: 1000)
  ├─ PubmedXmlItemReader (XML 파싱)
  ├─ PubmedProcessor (데이터 변환)
  └─ PubmedItemWriter (DB 저장)

Step 3: vectorizeStep
  └─ VectorizeTasklet
     └─ OpenAI text-embedding-3-small (1536차원)
     └─ 배치 벡터화 (100개씩)

Step 4: cleanupStep
  └─ FileCleanupTasklet
     └─ 처리된 파일 정리
        ↓
PostgreSQL (46 tables)
├─ PubMed 엔티티: 38개
├─ Spring Batch 메타데이터: 7개
└─ 벡터 저장소: 1개 (pgvector)
```

### 프로젝트 구조

```
src/main/java/io/brillianttiger/bio/datacollector/
├── batch/                          # Spring Batch 설정
│   ├── config/
│   │   └── PubmedBatchConfig.java  # Job, Step 정의
│   ├── tasklet/
│   │   ├── FtpDownloadTasklet.java # FTP 다운로드
│   │   └── FileCleanupTasklet.java # 파일 정리
│   ├── reader/
│   │   └── PubmedXmlItemReader.java # XML 파서
│   ├── processor/
│   │   └── PubmedProcessor.java     # 데이터 변환
│   └── writer/
│       └── PubmedItemWriter.java    # DB 저장
├── pubmed/                          # PubMed 도메인
│   ├── entity/                      # 38개 JPA 엔티티
│   ├── repository/                  # Spring Data JPA
│   └── api/                         # Service, DTO
├── vectorstore/                     # 벡터 저장소
│   ├── entity/
│   │   └── PubmedArticleVector.java
│   ├── repository/
│   │   └── PubmedArticleVectorRepository.java
│   └── service/
│       └── VectorStoreService.java
└── config/
    └── MockEmbeddingModelConfig.java # Mock 설정
```

---

## 🚀 빠른 시작

### 사전 요구사항

- **Java 21+**
- **Docker & Docker Compose**
- **10GB+ 디스크 공간** (대량 XML 파일 처리 시)

### 1. PostgreSQL + pgvector 실행

```bash
docker-compose up -d
```

### 2. pgvector extension 확인

```bash
PGPASSWORD=postgres psql -h localhost -U postgres -d pubmed_db \
  -c "SELECT * FROM pg_available_extensions WHERE name = 'vector';"
```

### 3. 배치 실행

#### Update 파일 처리 (일일 업데이트)
```bash
./gradlew bootRun --args='--batch.run.update=true'

# 또는 JAR 실행
java -jar build/libs/data-collector.jar --batch.run.update=true
```

#### Baseline 파일 처리 (전체 데이터)
```bash
./gradlew bootRun --args='--batch.run.baseline=true'

# 또는 JAR 실행
java -jar build/libs/data-collector.jar --batch.run.baseline=true
```

⚠️ **주의**: Baseline은 1,500+ 파일 다운로드 (10-12시간 소요, 10GB+ 필요)

### 4. 데이터 확인

```bash
# PostgreSQL 접속
PGPASSWORD=postgres psql -h localhost -U postgres -d pubmed_db

# 저장된 논문 확인
SELECT pmid, article_title FROM pubmed_article ORDER BY pmid DESC LIMIT 10;

# 전체 논문 수
SELECT COUNT(*) FROM pubmed_article;
```

### 5. REST API 실행 및 접근

```bash
# 애플리케이션 실행 (API 서버 모드)
./gradlew bootRun

# Swagger UI 접속
open http://localhost:8080/swagger-ui.html
```

### 6. OpenAI API 설정 (선택사항)

실제 벡터화를 위해서는 application.yaml에 OpenAI API 키 설정:

```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      embedding:
        options:
          model: text-embedding-3-small
```

API 키 없이도 Mock EmbeddingModel로 파이프라인 실행 가능

---

## 📡 REST API

### Swagger UI
```
http://localhost:8080/swagger-ui.html
```

### 주요 엔드포인트

#### Article API

```bash
# 논문 상세 조회
GET /api/v1/articles/{pmid}

# 논문 목록 조회 (페이징)
GET /api/v1/articles?page=0&size=20&sort=pmid,desc

# 통계 정보
GET /api/v1/articles/stats

# 키워드 검색
GET /api/v1/articles/search?keyword=CRISPR&page=0&size=20

# MeSH Term 필터링
GET /api/v1/articles/mesh/CRISPR-Cas%20Systems?page=0&size=20
```

#### Search API (Vector Similarity)

```bash
# 자연어 쿼리 검색
POST /api/v1/search/similarity
Content-Type: application/json

{
  "query": "CRISPR gene editing in cancer therapy",
  "meshTerm": "CRISPR-Cas Systems",
  "topK": 10
}

# PMID 기반 유사 논문 검색
GET /api/v1/search/similar/38000001?topK=10
```

---

## 🧪 테스트

### 테스트 실행

```bash
# 전체 테스트
./gradlew test

# 특정 테스트
./gradlew test --tests SimpleBatchExecutionTest
./gradlew test --tests BatchJobExecutionTest
./gradlew test --tests RealDataBatchTest
```

### 테스트 종류

#### SimpleBatchExecutionTest
- Reader → Storage 직접 실행
- 샘플 XML 파일 처리
- DB 저장 검증

#### BatchJobExecutionTest
- 전체 Spring Batch Job 실행
- JobLauncher 기반
- 샘플 데이터 처리

#### RealDataBatchTest
- 실제 다운로드된 파일 처리
- 대용량 XML 파싱
- 실전 검증

---

## 🗄️ 데이터베이스 스키마

### 총 46개 테이블

```
├─ PubMed 엔티티: 38개
│  ├─ pubmed_article (메인)
│  ├─ pubmed_author + affiliation + identifier
│  ├─ pubmed_mesh_heading + qualifier
│  ├─ pubmed_reference + article_id
│  ├─ pubmed_keyword
│  ├─ pubmed_grant
│  ├─ pubmed_chemical
│  └─ ... (32개 관련 테이블)
├─ Spring Batch 메타데이터: 7개
└─ 벡터 저장소: 1개
```

### Flyway 마이그레이션

#### V0__enable_pgvector_extension.sql
- PostgreSQL pgvector extension 활성화
- 벡터 데이터 타입 사용 가능

#### V1__create_pubmed_complete_schema.sql (941 lines)
- 38개 PubMed 엔티티 테이블 생성
- 36개 FK 제약조건 (CASCADE DELETE)
- 인덱스 및 트리거 설정
- 배치 실행 이력 테이블

#### V2__create_vector_store_schema.sql
- pubmed_article_vectors 테이블 (1536차원)
- HNSW 벡터 검색 인덱스
- GIN 인덱스 (MeSH terms)

### 주요 테이블 구조

```sql
-- 메인 논문 테이블
pubmed_article (
    pmid BIGINT PRIMARY KEY,
    article_title TEXT NOT NULL,
    abstract_text TEXT,
    pub_year INTEGER,
    journal_title VARCHAR(500),
    language VARCHAR(10),
    ...
);

-- 저자 정보
pubmed_author (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    last_name VARCHAR(200),
    fore_name VARCHAR(200),
    initials VARCHAR(20),
    ...
);

-- MeSH 용어
pubmed_mesh_heading (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    descriptor_name VARCHAR(500),
    major_topic_yn BOOLEAN,
    ...
);

-- 벡터 저장소
pubmed_article_vectors (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT UNIQUE REFERENCES pubmed_article(pmid) ON DELETE CASCADE,
    title_vector vector(1536),
    abstract_vector vector(1536),
    combined_vector vector(1536),
    mesh_terms TEXT[],
    ...
);

-- HNSW 인덱스 (빠른 벡터 검색)
CREATE INDEX idx_vectors_combined_hnsw
ON pubmed_article_vectors
USING hnsw (combined_vector vector_cosine_ops);

-- GIN 인덱스 (MeSH 배열 검색)
CREATE INDEX idx_vectors_mesh_terms
ON pubmed_article_vectors
USING GIN (mesh_terms);
```

### Foreign Key 제약조건

36개 FK 제약조건이 V1 마이그레이션에 포함되어 자동으로 설정됩니다:

```sql
-- 예시
ALTER TABLE pubmed_author
    ADD CONSTRAINT fk_author_article
    FOREIGN KEY (pmid) REFERENCES pubmed_article(pmid) ON DELETE CASCADE;

ALTER TABLE pubmed_mesh_qualifier
    ADD CONSTRAINT fk_mesh_qualifier_mesh_heading
    FOREIGN KEY (mesh_heading_id) REFERENCES pubmed_mesh_heading(id) ON DELETE CASCADE;
```

---

## 📊 실행 결과

### 성공적으로 완료된 작업

✅ PostgreSQL + pgvector 환경 구축
✅ 46개 테이블 생성 및 FK 제약조건 설정
✅ NCBI FTP 서버 연결 성공
✅ 5개 실제 PubMed XML 파일 다운로드 (1.4GB)
- pubmed26n1335.xml (220 MB)
- pubmed26n1336.xml (377 MB)
- pubmed26n1337.xml (122 MB)
- pubmed26n1338.xml (249 MB)
- pubmed26n1339.xml (415 MB)

✅ 샘플 데이터로 end-to-end 파이프라인 검증
✅ 38개 엔티티 타입 모두 정상 저장 확인
✅ REST API 전체 구현 및 Swagger 문서화 완료
✅ 벡터 검색 API 구현 및 테스트 완료
✅ 에러 핸들링 개선 (XML skip, FTP 재시도)
✅ Baseline Job 구현 완료

### 에러 핸들링

✅ **XML 파싱 에러**: malformed XML 파일 skip & continue 처리
✅ **FTP 다운로드 실패**: Exponential backoff 방식 재시도 로직 (최대 3회)

---

## 🔧 설정

### application.yaml

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/pubmed_db
    username: postgres
    password: postgres

  jpa:
    hibernate:
      ddl-auto: validate  # Flyway 마이그레이션 사용
    properties:
      hibernate:
        jdbc:
          batch_size: 1000  # 배치 insert 최적화
        order_inserts: true

  batch:
    job:
      enabled: false  # 자동 실행 방지 (CLI 플래그로 제어)

  modulith:
    events:
      enabled: false  # 이벤트 비활성화

# FTP 설정
ftp:
  ncbi:
    host: ftp.ncbi.nlm.nih.gov
    username: anonymous
    password: anonymous@
    remote-directory-update: /pubmed/updatefiles
    remote-directory-baseline: /pubmed/baseline
```

### MockEmbeddingModelConfig

OpenAI API 키 없이도 파이프라인 실행 가능:

```java
@Bean
@ConditionalOnMissingBean(EmbeddingModel.class)
public EmbeddingModel mockEmbeddingModel() {
    // 개발/테스트 환경용 Mock
    // 벡터화 단계를 건너뛰고 Zero Vector 저장
}
```

---

## 📝 향후 개선 사항

### 1. 성능 최적화
- [ ] 멀티스레드 XML 파싱
- [ ] 벡터화 배치 크기 최적화
- [ ] DB connection pool 튜닝
- [ ] 손상된 파일 감지 및 자동 재다운로드

### 2. 모니터링 & 관리
- [ ] 배치 실행 상태 대시보드
- [ ] 실패 알림 (Slack/Email)
- [ ] 성능 메트릭 수집 (Prometheus/Grafana)
- [ ] API 사용량 모니터링

### 3. 운영 기능
- [ ] 증분 업데이트 로직 개선
- [ ] 중복 데이터 처리
- [ ] 벡터 재생성 배치 작업
- [ ] 데이터 백업 및 복구

---

## 🛠️ 기술 스택

### Core
- **Java 21**
- **Spring Boot 3.3.7**
- **Spring Batch**
- **Spring Data JPA**
- **Hibernate 6.5.3**

### Database
- **PostgreSQL 16.11**
- **pgvector 0.8.1**
- **Flyway**

### Libraries
- **pubmed-parser 1.0.0** (XML 파싱)
- **Spring AI** (벡터화 - OpenAI, AWS Bedrock)
- **SpringDoc OpenAPI 2.3.0** (Swagger UI)
- **Apache Commons Compress** (압축 해제)
- **Commons Net** (FTP)

---

## 📚 문서

자세한 구현 내용은 [IMPLEMENTATION_SUMMARY.md](IMPLEMENTATION_SUMMARY.md) 참조

---

## 👨‍💻 개발자

**Yeongyu Yang**
- Email: ygyang0302@gmail.com
- Date: 2026-02-06
- Version: 1.0.0

---

## 📝 라이선스

MIT License
