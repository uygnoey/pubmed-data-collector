package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedReference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedReference Repository
 * KR: PubmedReference 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedReference entity
 */
@Repository
public interface PubmedReferenceRepository extends JpaRepository<PubmedReference, Long> {
}
