package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedElocationId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedElocationId Repository
 * KR: PubmedElocationId 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedElocationId entity
 */
@Repository
public interface PubmedElocationIdRepository extends JpaRepository<PubmedElocationId, Long> {
}
