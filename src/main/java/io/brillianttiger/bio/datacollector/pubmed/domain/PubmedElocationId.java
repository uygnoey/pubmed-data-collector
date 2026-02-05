package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "pubmed_elocation_id")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedElocationId {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pmid", nullable = false)
    private Long pmid;

    @Column(name = "eid_type", nullable = false, length = 20)
    private String eidType;

    @Column(name = "valid_yn")
    private Boolean validYn;

    @Column(name = "elocation_id", nullable = false, length = 200)
    private String elocationId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
