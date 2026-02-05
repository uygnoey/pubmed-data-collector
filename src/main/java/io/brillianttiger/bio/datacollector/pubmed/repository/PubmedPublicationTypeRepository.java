package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedPublicationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedPublicationType Repository
 * KR: PubmedPublicationType 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedPublicationType entity
 */
@Repository
public interface PubmedPublicationTypeRepository extends JpaRepository<PubmedPublicationType, Long> {
}
