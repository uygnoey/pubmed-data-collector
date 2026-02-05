package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedGeneSymbol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedGeneSymbol Repository
 * KR: PubmedGeneSymbol 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedGeneSymbol entity
 */
@Repository
public interface PubmedGeneSymbolRepository extends JpaRepository<PubmedGeneSymbol, Long> {
}
