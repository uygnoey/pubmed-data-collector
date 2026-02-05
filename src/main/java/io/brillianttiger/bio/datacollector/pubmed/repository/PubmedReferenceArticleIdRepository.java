package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedReferenceArticleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedReferenceArticleId Repository
 * KR: PubmedReferenceArticleId 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedReferenceArticleId entity
 */
@Repository
public interface PubmedReferenceArticleIdRepository extends JpaRepository<PubmedReferenceArticleId, Long> {
}
