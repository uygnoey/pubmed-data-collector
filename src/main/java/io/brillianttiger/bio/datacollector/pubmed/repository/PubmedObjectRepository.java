package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedObject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedObject Repository
 * KR: PubmedObject 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedObject entity
 */
@Repository
public interface PubmedObjectRepository extends JpaRepository<PubmedObject, Long> {
}
