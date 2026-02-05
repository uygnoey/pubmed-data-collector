package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedInvestigatorIdentifier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedInvestigatorIdentifier Repository
 * KR: PubmedInvestigatorIdentifier 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedInvestigatorIdentifier entity
 */
@Repository
public interface PubmedInvestigatorIdentifierRepository extends JpaRepository<PubmedInvestigatorIdentifier, Long> {
}
