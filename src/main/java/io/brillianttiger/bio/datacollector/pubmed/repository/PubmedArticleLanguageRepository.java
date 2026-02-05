package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticleLanguage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedArticleLanguage Repository
 * KR: PubmedArticleLanguage 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedArticleLanguage entity
 */
@Repository
public interface PubmedArticleLanguageRepository extends JpaRepository<PubmedArticleLanguage, Long> {
}
