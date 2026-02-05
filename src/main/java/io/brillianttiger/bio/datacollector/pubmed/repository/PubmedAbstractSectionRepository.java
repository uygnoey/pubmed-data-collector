package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedAbstractSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedAbstractSection Repository
 * KR: PubmedAbstractSection 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedAbstractSection entity
 */
@Repository
public interface PubmedAbstractSectionRepository extends JpaRepository<PubmedAbstractSection, Long> {
}
