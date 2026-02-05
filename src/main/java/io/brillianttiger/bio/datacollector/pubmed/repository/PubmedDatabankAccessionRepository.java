package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedDatabankAccession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedDatabankAccession Repository
 * KR: PubmedDatabankAccession 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedDatabankAccession entity
 */
@Repository
public interface PubmedDatabankAccessionRepository extends JpaRepository<PubmedDatabankAccession, Long> {
}
