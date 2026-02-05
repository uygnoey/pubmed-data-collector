package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedOtherAbstract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedOtherAbstract Repository
 * KR: PubmedOtherAbstract 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedOtherAbstract entity
 */
@Repository
public interface PubmedOtherAbstractRepository extends JpaRepository<PubmedOtherAbstract, Long> {
}
