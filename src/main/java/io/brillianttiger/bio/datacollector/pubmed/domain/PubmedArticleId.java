package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "pubmed_article_id")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedArticleId {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pmid", nullable = false)
    private Long pmid;

    @Column(name = "id_type", nullable = false, length = 20)
    private String idType;

    @Column(name = "article_id", nullable = false, length = 200)
    private String articleId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
