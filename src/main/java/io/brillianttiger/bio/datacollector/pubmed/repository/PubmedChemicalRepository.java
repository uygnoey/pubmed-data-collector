package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedChemical;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedChemical Repository
 * KR: PubmedChemical 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedChemical entity
 */
@Repository
public interface PubmedChemicalRepository extends JpaRepository<PubmedChemical, Long> {
}
