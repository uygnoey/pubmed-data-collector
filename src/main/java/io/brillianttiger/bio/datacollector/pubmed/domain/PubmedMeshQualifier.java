package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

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

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
