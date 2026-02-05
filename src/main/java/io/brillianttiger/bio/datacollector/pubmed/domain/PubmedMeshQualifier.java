package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

/**
 * PubMed MeSH Qualifier 정보
 * KR: MeSH 한정어 정보
 * EN: MeSH qualifier information
 */
@Entity
@Table(name = "pubmed_mesh_qualifier")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedMeshQualifier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "mesh_heading_id", nullable = false)
    private Long meshHeadingId;

    @Column(name = "qualifier_name", nullable = false, length = 500)
    private String qualifierName;

    @Column(name = "qualifier_ui", nullable = false, length = 50)
    private String qualifierUi;

    @Column(name = "major_yn")
    private Boolean majorYn;

    @Column(name = "auto_hm")
    private Boolean autoHm;

    @Column(name = "qualifier_order", nullable = false)
    private Integer qualifierOrder;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
