package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

/**
 * PubMed Grant 정보
 * KR: 연구비 지원 정보
 * EN: Research grant information
 */
@Entity
@Table(name = "pubmed_grant")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedGrant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pmid", nullable = false)
    private Long pmid;

    @Column(name = "grant_id", length = 200)
    private String grantId;

    @Column(name = "acronym", length = 50)
    private String acronym;

    @Column(name = "agency", length = 500)
    private String agency;

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "grant_order")
    private Integer grantOrder;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
