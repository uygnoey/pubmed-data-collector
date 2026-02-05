package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedPubDateHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedPubDateHistory Repository
 * KR: PubmedPubDateHistory 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedPubDateHistory entity
 */
@Repository
public interface PubmedPubDateHistoryRepository extends JpaRepository<PubmedPubDateHistory, Long> {
}
