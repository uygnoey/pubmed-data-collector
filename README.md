# PubMed Data Collector with Vector Search

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.7-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![pgvector](https://img.shields.io/badge/pgvector-PostgreSQL-blue.svg)](https://github.com/pgvector/pgvector)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

**PubMed 논문 데이터를 자동 수집하고 AI 임베딩으로 벡터화하여 유사 논문 검색을 제공하는 Spring Batch 기반 시스템**

---

## 🎯 프로젝트 개요

이 프로젝트는 NCBI PubMed FTP 서버에서 전 세계 바이오메디컬 논문 메타데이터(약 3,700만 건)를 자동으로 수집하여:

1. **PostgreSQL에 완전한 메타데이터 저장** (38개 엔티티, PubMed DTD 2025-01-01 기준)
2. **AI 임베딩 생성** (OpenAI/AWS Titan)
3. **pgvector에 저장** (Title + Abstract + MeSH Terms)
4. **유사 논문 검색 API 제공** (MeSH Term 필터링 지원)

### 핵심 기능

✅ **자동 데이터 수집**: FTP 다운로드 → XML 파싱 → DB 저장
✅ **벡터 검색**: 자연어 쿼리로 유사 논문 검색
✅ **MeSH Term 필터링**: 의학 주제 표제어 기반 정밀 검색
✅ **REST API**: 논문 조회 및 검색 API
✅ **Spring Modulith**: 모듈화된 확장 가능 아키텍처

---

## 🏗️ 아키텍처

### 시스템 구성도

```
NCBI FTP Server (ftp.ncbi.nlm.nih.gov)
        ↓
[Spring Batch Pipeline]
1. FTP Download (Baseline 1,500+ files / Daily Updates)
2. XML Parsing (pubmed-parser)
3. PostgreSQL Storage (38 tables)
4. Vectorization (OpenAI/AWS Titan embedding)
5. pgvector Storage (HNSW index)
        ↓
[REST API]
- Similarity Search (with MeSH filtering)
- Article Query
- Statistics
```

### 모듈 구조 (Spring Modulith)

```
io.brillianttiger.bio.datacollector/
├── pubmed/           # PubMed 도메인 (38 entities + repositories)
├── ftp/              # FTP 다운로드 및 압축 해제
├── batch/            # Spring Batch 작업 (Reader/Processor/Writer)
├── vectorstore/      # 벡터 저장소 (pgvector)
└── api/              # REST API (Search/Article/Stats)
```

---

## 🚀 빠른 시작

### 사전 요구사항

- **Java 21+**
- **Docker & Docker Compose**
- **OpenAI API Key** 또는 **AWS Credentials** (임베딩용)
- **10GB+ 디스크 공간** (Baseline 수집 시)

### 1. 환경 변수 설정

`.env` 파일 생성:

```bash
# OpenAI (선택 1)
EMBEDDING_PROVIDER=openai
OPENAI_API_KEY=your-openai-api-key

# 또는 AWS Titan (선택 2)
#EMBEDDING_PROVIDER=aws-titan
#AWS_REGION=us-east-1
#AWS_ACCESS_KEY=your-access-key
#AWS_SECRET_KEY=your-secret-key
```

### 2. Docker Compose로 PostgreSQL + pgvector 시작

```bash
docker-compose up -d
```

### 3. 애플리케이션 빌드 및 실행

```bash
./gradlew build
./gradlew bootRun
```

### 4. Swagger UI 접속

```
http://localhost:8080/swagger-ui.html
```

---

## 📡 REST API

### 벡터 검색 API

#### 1. 유사 논문 검색

```bash
POST /api/v1/search/similarity
Content-Type: application/json

{
  "query": "CRISPR gene editing in cancer therapy",
  "meshTerm": "CRISPR-Cas Systems",
  "topK": 10
}
```

**응답:**
```json
{
  "query": "CRISPR gene editing in cancer therapy",
  "meshFilter": "CRISPR-Cas Systems",
  "totalHits": 10,
  "articles": [
    {
      "pmid": 36245678,
      "title": "CRISPR-Cas9 mediated gene editing...",
      "abstractText": "We developed a novel CRISPR approach...",
      "meshTerms": ["CRISPR-Cas Systems", "Gene Editing", "Neoplasms"],
      "pubYear": 2024,
      "journalTitle": "Nature Medicine",
      "language": "eng",
      "similarityScore": 0.92
    }
  ],
  "searchTimeMs": 45
}
```

#### 2. PMID 기반 유사 논문 찾기

```bash
GET /api/v1/search/similar/36245678?topK=5
```

### 논문 조회 API

#### 3. 논문 상세 조회

```bash
GET /api/v1/articles/36245678
```

#### 4. 통계 정보

```bash
GET /api/v1/articles/stats
```

**응답:**
```json
{
  "totalArticles": 37000000,
  "totalVectors": 5000000,
  "vectorizationRate": "13.51%",
  "pendingVectorization": 32000000
}
```

---

## ⚙️ 배치 작업 실행

### Baseline 수집 (전체 데이터, 수동 실행)

```bash
curl -X POST http://localhost:8080/batch/pubmedBaselineJob
```

### Daily Update 수집 (자동 실행: 매일 새벽 1시)

```bash
# 수동 실행
curl -X POST http://localhost:8080/batch/pubmedUpdateJob
```

---

## 🗄️ 데이터베이스 스키마

### PostgreSQL 테이블 (38개)

**핵심 테이블:**
- `pubmed_article` (Aggregate Root)
- `pubmed_author` + `pubmed_author_affiliation` + `pubmed_author_identifier`
- `pubmed_mesh_heading` + `pubmed_mesh_qualifier`
- `pubmed_keyword`, `pubmed_grant`, `pubmed_chemical`
- ...총 38개 테이블

### pgvector 테이블

```sql
CREATE TABLE pubmed_article_vectors (
    id BIGSERIAL PRIMARY KEY,
    pmid BIGINT UNIQUE NOT NULL,
    embedding vector(1536) NOT NULL,  -- OpenAI/AWS Titan
    mesh_terms TEXT[] NOT NULL,       -- MeSH 필터링용
    title TEXT NOT NULL,
    abstract TEXT,
    pub_year INTEGER,
    journal_title VARCHAR(500),
    embedding_model VARCHAR(100),
    ...
);

-- HNSW 인덱스 (빠른 벡터 검색)
CREATE INDEX idx_vectors_embedding_hnsw
ON pubmed_article_vectors
USING hnsw (embedding vector_cosine_ops);

-- GIN 인덱스 (MeSH 배열 검색)
CREATE INDEX idx_vectors_mesh_terms
ON pubmed_article_vectors
USING GIN (mesh_terms);
```

---

## 🧪 테스트

```bash
# 전체 테스트 실행
./gradlew test

# Repository 테스트만
./gradlew test --tests "*Repository*"

# Integration 테스트
./gradlew test --tests "*IntegrationTest"
```

---

## 📊 성능 및 예상 비용

### 처리 성능

| 작업 | 예상 소요 시간 | 비고 |
|------|---------------|------|
| Baseline 수집 (1,500 files) | 10-12시간 | FTP 다운로드 + XML 파싱 + DB 저장 |
| Daily Update (5,000 articles) | 5-10분 | 일일 자동 실행 |
| 벡터화 (3,700만 건) | 15-20시간 | OpenAI API 호출 |
| 벡터 검색 | 10-50ms | HNSW 인덱스 사용 |

### 임베딩 비용 (1회 전체 처리 기준)

| 제공자 | 모델 | 비용 (3,700만 건) |
|-------|------|------------------|
| **OpenAI** | text-embedding-3-small | ~$740 |
| **AWS Titan** | titan-embed-text-v1 | ~$370 |
| **일일 업데이트** (5,000건) | - | ~$0.10/일 |

---

## 🔧 설정

### application.yaml 주요 설정

```yaml
# 벡터 저장소 설정
vectorstore:
  embedding:
    provider: openai  # 'openai' 또는 'aws-titan'
    batch-size: 100   # 임베딩 배치 크기

# 배치 스케줄
batch:
  schedule:
    update-cron: "0 0 1 * * ?"  # 매일 새벽 1시
  chunk-size: 1000
  retry-limit: 3

# Spring AI
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      embedding:
        options:
          model: text-embedding-3-small
```

---

## 📈 모니터링

### Actuator 엔드포인트

```bash
# Health Check
GET http://localhost:8080/actuator/health

# Metrics
GET http://localhost:8080/actuator/metrics
```

---

## 🛠️ 기술 스택

| 카테고리 | 기술 |
|---------|------|
| **Language** | Java 21 |
| **Framework** | Spring Boot 3.3.7, Spring Batch 5.x |
| **Architecture** | Spring Modulith 1.2.7 |
| **Database** | PostgreSQL 16 + pgvector |
| **Migration** | Flyway |
| **Embedding** | Spring AI (OpenAI, AWS Bedrock) |
| **API Docs** | Swagger/OpenAPI 3.0 |
| **Build** | Gradle 8.x (Kotlin DSL) |
| **Container** | Docker Compose |

---

## 📝 라이선스

MIT License

---

## 🤝 기여

Contributions are welcome! Please feel free to submit a Pull Request.

---

## 📧 문의

- **이슈 트래킹**: [GitHub Issues](https://github.com/your-repo/issues)
- **이메일**: your-email@example.com

---

**Made with ❤️ using Spring Boot + pgvector + AI Embeddings**
