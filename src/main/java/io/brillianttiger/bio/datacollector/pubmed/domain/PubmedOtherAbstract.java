package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "pubmed_other_abstract")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedOtherAbstract {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pmid", nullable = false)
    private Long pmid;

    @Column(name = "abstract_type", nullable = false, length = 50)
    private String abstractType;

    @Column(name = "abstract_language", length = 10)
    private String abstractLanguage;

    @Column(name = "abstract_text", columnDefinition = "TEXT")
    private String abstractText;

    @Column(name = "copyright_information", columnDefinition = "TEXT")
    private String copyrightInformation;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
