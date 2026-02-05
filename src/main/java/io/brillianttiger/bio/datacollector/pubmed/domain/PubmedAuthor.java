package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * PubMed 저자 정보
 * KR: 논문 저자 정보
 * EN: Article author information
 */
@Entity
@Table(name = "pubmed_author")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedAuthor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pmid", nullable = false)
    private Long pmid;

    @Column(name = "last_name", length = 200)
    private String lastName;

    @Column(name = "fore_name", length = 200)
    private String foreName;

    @Column(name = "first_name", length = 200)
    private String firstName;

    @Column(name = "middle_name", length = 200)
    private String middleName;

    @Column(name = "initials", length = 50)
    private String initials;

    @Column(name = "suffix", length = 50)
    private String suffix;

    @Column(name = "collective_name", length = 500)
    private String collectiveName;

    @Column(name = "valid_yn")
    private Boolean validYn;

    @Column(name = "equal_contrib")
    private Boolean equalContrib;

    @Column(name = "author_order", nullable = false)
    private Integer authorOrder;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
