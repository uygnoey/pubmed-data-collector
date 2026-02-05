package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

/**
 * PubMed 저자 소속 정보
 * KR: 저자의 소속 기관 정보
 * EN: Author affiliation information
 */
@Entity
@Table(name = "pubmed_author_affiliation")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedAuthorAffiliation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "author_id", nullable = false)
    private Long authorId;

    @Column(name = "affiliation", nullable = false, columnDefinition = "TEXT")
    private String affiliation;

    @Column(name = "affiliation_order", nullable = false)
    private Integer affiliationOrder;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
