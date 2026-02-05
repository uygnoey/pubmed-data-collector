package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedArticleId Repository
 * KR: PubmedArticleId 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedArticleId entity
 */
@Repository
public interface PubmedArticleIdRepository extends JpaRepository<PubmedArticleId, Long> {
}
