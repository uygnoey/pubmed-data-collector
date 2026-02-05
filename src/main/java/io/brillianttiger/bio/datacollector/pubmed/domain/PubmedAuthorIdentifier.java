package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

/**
 * PubMed 저자 식별자
 * KR: 저자의 ORCID, ResearcherID 등 식별자 정보
 * EN: Author identifier information (ORCID, ResearcherID, etc.)
 */
@Entity
@Table(name = "pubmed_author_identifier")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedAuthorIdentifier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "author_id", nullable = false)
    private Long authorId;

    @Column(name = "source", nullable = false, length = 100)
    private String source;

    @Column(name = "identifier", nullable = false, length = 200)
    private String identifier;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
