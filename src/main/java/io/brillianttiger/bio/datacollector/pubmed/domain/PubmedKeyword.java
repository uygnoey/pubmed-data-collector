package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * PubMed Keyword
 * KR: 키워드
 * EN: Keywords
 */
@Entity
@Table(name = "pubmed_keyword")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedKeyword {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pmid", nullable = false)
    private Long pmid;

    @Column(name = "keyword", nullable = false, length = 500)
    private String keyword;

    @Column(name = "major_topic_yn")
    private Boolean majorTopicYn;

    @Column(name = "owner", length = 20)
    private String owner;

    @Column(name = "keyword_order", nullable = false)
    private Integer keywordOrder;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
