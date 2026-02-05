package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "pubmed_other_abstract_section")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedOtherAbstractSection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "other_abstract_id", nullable = false)
    private Long otherAbstractId;

    @Column(name = "label", length = 200)
    private String label;

    @Column(name = "nlm_category", length = 20)
    private String nlmCategory;

    @Column(name = "section_text", columnDefinition = "TEXT")
    private String sectionText;

    @Column(name = "section_order", nullable = false)
    private Integer sectionOrder;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
