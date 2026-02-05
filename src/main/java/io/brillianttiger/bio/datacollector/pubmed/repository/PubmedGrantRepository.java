package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedGrant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedGrant Repository
 * KR: PubmedGrant 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedGrant entity
 */
@Repository
public interface PubmedGrantRepository extends JpaRepository<PubmedGrant, Long> {
}
