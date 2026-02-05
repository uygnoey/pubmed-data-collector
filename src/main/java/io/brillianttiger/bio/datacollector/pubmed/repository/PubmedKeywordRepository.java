package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedKeyword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedKeyword Repository
 * KR: PubmedKeyword 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedKeyword entity
 */
@Repository
public interface PubmedKeywordRepository extends JpaRepository<PubmedKeyword, Long> {
}
