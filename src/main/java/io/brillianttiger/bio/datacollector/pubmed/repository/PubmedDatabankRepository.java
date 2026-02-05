package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedDatabank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedDatabank Repository
 * KR: PubmedDatabank 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedDatabank entity
 */
@Repository
public interface PubmedDatabankRepository extends JpaRepository<PubmedDatabank, Long> {
}
