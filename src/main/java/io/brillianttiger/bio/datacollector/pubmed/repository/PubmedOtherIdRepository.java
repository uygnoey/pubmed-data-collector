package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedOtherId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedOtherId Repository
 * KR: PubmedOtherId 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedOtherId entity
 */
@Repository
public interface PubmedOtherIdRepository extends JpaRepository<PubmedOtherId, Long> {
}
