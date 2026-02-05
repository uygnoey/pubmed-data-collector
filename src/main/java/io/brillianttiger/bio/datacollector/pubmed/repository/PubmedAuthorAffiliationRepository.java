package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedAuthorAffiliation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedAuthorAffiliation Repository
 * KR: PubmedAuthorAffiliation 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedAuthorAffiliation entity
 */
@Repository
public interface PubmedAuthorAffiliationRepository extends JpaRepository<PubmedAuthorAffiliation, Long> {
}
