package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedGeneralNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedGeneralNote Repository
 * KR: PubmedGeneralNote 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedGeneralNote entity
 */
@Repository
public interface PubmedGeneralNoteRepository extends JpaRepository<PubmedGeneralNote, Long> {
}
