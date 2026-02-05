package io.brillianttiger.bio.datacollector.vectorstore.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * PubMed 논문 벡터 엔티티 / PubMed Article Vector Entity
 *
 * KR: 논문의 임베딩 벡터 및 검색 메타데이터 저장
 * EN: Store embedding vectors and search metadata for articles
 */
@Entity
@Table(name = "pubmed_article_vectors")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedArticleVector {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * PubMed ID (외래키) / PubMed ID (Foreign Key)
     */
    @Column(name = "pmid", nullable = false, unique = true)
    private Long pmid;

    /**
     * 임베딩 벡터 (1536 차원) / Embedding Vector (1536 dimensions)
     * KR: OpenAI text-embedding-3-small 또는 AWS Titan
     * EN: OpenAI text-embedding-3-small or AWS Titan
     */
    @Column(name = "embedding", nullable = false, columnDefinition = "vector(1536)")
    private float[] embedding;

    /**
     * MeSH Terms (필터링용) / MeSH Terms (for filtering)
     * KR: 의학 주제 표제어 목록
     * EN: Medical Subject Headings list
     */
    @Column(name = "mesh_terms", nullable = false, columnDefinition = "TEXT[]")
    private String[] meshTerms;

    /**
     * 논문 제목 / Article Title
     */
    @Column(name = "title", nullable = false, columnDefinition = "TEXT")
    private String title;

    /**
     * 논문 초록 / Article Abstract
     */
    @Column(name = "abstract", columnDefinition = "TEXT")
    private String abstractText;

    /**
     * 출판 연도 / Publication Year
     */
    @Column(name = "pub_year")
    private Integer pubYear;

    /**
     * 출판 월 / Publication Month
     */
    @Column(name = "pub_month")
    private Integer pubMonth;

    /**
     * 저널 제목 / Journal Title
     */
    @Column(name = "journal_title", length = 500)
    private String journalTitle;

    /**
     * 언어 / Language
     */
    @Column(name = "language", length = 10)
    private String language;

    /**
     * 임베딩 모델명 / Embedding Model Name
     * KR: 'openai-3-small', 'aws-titan-v1' 등
     * EN: 'openai-3-small', 'aws-titan-v1', etc.
     */
    @Column(name = "embedding_model", nullable = false, length = 100)
    private String embeddingModel;

    /**
     * 임베딩 생성 시각 / Embedding Creation Timestamp
     */
    @Column(name = "embedding_created_at", nullable = false)
    private LocalDateTime embeddingCreatedAt;

    /**
     * 생성 시각 / Created Timestamp
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 수정 시각 / Updated Timestamp
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * 임베딩 텍스트 생성 / Generate embedding text
     *
     * KR: Title + Abstract + MeSH Terms를 결합하여 임베딩용 텍스트 생성
     * EN: Combine title, abstract, and MeSH terms for embedding
     *
     * @return 임베딩용 텍스트 / Text for embedding
     */
    public String generateEmbeddingText() {
        StringBuilder text = new StringBuilder();

        // Title
        text.append("Title: ").append(title).append("\n\n");

        // Abstract
        if (abstractText != null && !abstractText.isEmpty()) {
            text.append("Abstract: ").append(abstractText).append("\n\n");
        }

        // MeSH Terms
        if (meshTerms != null && meshTerms.length > 0) {
            text.append("MeSH Terms: ").append(String.join(", ", meshTerms));
        }

        return text.toString();
    }
}
