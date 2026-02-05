package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticleDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedArticleDate Repository
 * KR: PubmedArticleDate 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedArticleDate entity
 */
@Repository
public interface PubmedArticleDateRepository extends JpaRepository<PubmedArticleDate, Long> {
}
