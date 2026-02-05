package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedAuthor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedAuthor Repository
 * KR: PubmedAuthor 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedAuthor entity
 */
@Repository
public interface PubmedAuthorRepository extends JpaRepository<PubmedAuthor, Long> {
}
