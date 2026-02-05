package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedInvestigatorAffiliation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedInvestigatorAffiliation Repository
 * KR: PubmedInvestigatorAffiliation 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedInvestigatorAffiliation entity
 */
@Repository
public interface PubmedInvestigatorAffiliationRepository extends JpaRepository<PubmedInvestigatorAffiliation, Long> {
}
