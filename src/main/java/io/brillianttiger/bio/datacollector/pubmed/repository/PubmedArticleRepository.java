package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedArticle Repository
 * KR: PubmedArticle 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedArticle entity
 */
@Repository
public interface PubmedArticleRepository extends JpaRepository<PubmedArticle, Long> {
}
