package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedAffiliationIdentifier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedAffiliationIdentifier Repository
 * KR: PubmedAffiliationIdentifier 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedAffiliationIdentifier entity
 */
@Repository
public interface PubmedAffiliationIdentifierRepository extends JpaRepository<PubmedAffiliationIdentifier, Long> {
}
