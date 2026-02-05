package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * PubMed MeSH Heading
 * KR: MeSH 의학 주제어
 * EN: Medical Subject Headings
 */
@Entity
@Table(name = "pubmed_mesh_heading")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedMeshHeading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pmid", nullable = false)
    private Long pmid;

    @Column(name = "descriptor_name", nullable = false, length = 500)
    private String descriptorName;

    @Column(name = "descriptor_ui", nullable = false, length = 50)
    private String descriptorUi;

    @Column(name = "descriptor_major_yn")
    private Boolean descriptorMajorYn;

    @Column(name = "descriptor_auto_hm")
    private Boolean descriptorAutoHm;

    @Column(name = "descriptor_type", length = 50)
    private String descriptorType;

    @Column(name = "mesh_order", nullable = false)
    private Integer meshOrder;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
