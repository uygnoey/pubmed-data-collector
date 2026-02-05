package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedObjectParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedObjectParam Repository
 * KR: PubmedObjectParam 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedObjectParam entity
 */
@Repository
public interface PubmedObjectParamRepository extends JpaRepository<PubmedObjectParam, Long> {
}
