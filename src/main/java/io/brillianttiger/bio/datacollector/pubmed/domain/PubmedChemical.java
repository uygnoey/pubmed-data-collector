package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

/**
 * PubMed Chemical 정보
 * KR: 화학물질 정보
 * EN: Chemical substance information
 */
@Entity
@Table(name = "pubmed_chemical")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedChemical {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pmid", nullable = false)
    private Long pmid;

    @Column(name = "registry_number", nullable = false, length = 100)
    private String registryNumber;

    @Column(name = "name_of_substance", nullable = false, length = 500)
    private String nameOfSubstance;

    @Column(name = "ui", nullable = false, length = 50)
    private String ui;

    @Column(name = "chemical_order")
    private Integer chemicalOrder;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
