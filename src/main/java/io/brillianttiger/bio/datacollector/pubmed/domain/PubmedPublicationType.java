package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

/**
 * PubMed Publication Type 정보
 * KR: 출판 유형 정보
 * EN: Publication type information
 */
@Entity
@Table(name = "pubmed_publication_type")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedPublicationType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pmid", nullable = false)
    private Long pmid;

    @Column(name = "publication_type", nullable = false, length = 200)
    private String publicationType;

    @Column(name = "ui", nullable = false, length = 50)
    private String ui;

    @Column(name = "pub_type_order", nullable = false)
    private Integer pubTypeOrder;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
