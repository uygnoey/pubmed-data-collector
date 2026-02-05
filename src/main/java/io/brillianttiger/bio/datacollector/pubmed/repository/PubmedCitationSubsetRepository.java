package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedCitationSubset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedCitationSubset Repository
 * KR: PubmedCitationSubset 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedCitationSubset entity
 */
@Repository
public interface PubmedCitationSubsetRepository extends JpaRepository<PubmedCitationSubset, Long> {
}
