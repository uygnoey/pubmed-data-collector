package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedPublicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedPublicationStatus Repository
 * KR: PubmedPublicationStatus 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedPublicationStatus entity
 */
@Repository
public interface PubmedPublicationStatusRepository extends JpaRepository<PubmedPublicationStatus, Long> {
}
