package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedCommentsCorrections;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedCommentsCorrections Repository
 * KR: PubmedCommentsCorrections 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedCommentsCorrections entity
 */
@Repository
public interface PubmedCommentsCorrectionsRepository extends JpaRepository<PubmedCommentsCorrections, Long> {
}
