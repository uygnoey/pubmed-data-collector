package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedMeshHeading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedMeshHeading Repository
 * KR: PubmedMeshHeading 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedMeshHeading entity
 */
@Repository
public interface PubmedMeshHeadingRepository extends JpaRepository<PubmedMeshHeading, Long> {
}
