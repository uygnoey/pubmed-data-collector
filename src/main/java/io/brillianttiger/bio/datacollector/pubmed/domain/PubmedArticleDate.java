package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "pubmed_article_date")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedArticleDate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pmid", nullable = false)
    private Long pmid;

    @Column(name = "date_type", length = 20)
    private String dateType;

    @Column(name = "pub_year", nullable = false)
    private Integer pubYear;

    @Column(name = "pub_month", nullable = false)
    private Integer pubMonth;

    @Column(name = "pub_day", nullable = false)
    private Integer pubDay;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
