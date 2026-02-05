package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedAuthorIdentifier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedAuthorIdentifier Repository
 * KR: PubmedAuthorIdentifier 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedAuthorIdentifier entity
 */
@Repository
public interface PubmedAuthorIdentifierRepository extends JpaRepository<PubmedAuthorIdentifier, Long> {
}
