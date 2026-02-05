package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedPersonalNameSubject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedPersonalNameSubject Repository
 * KR: PubmedPersonalNameSubject 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedPersonalNameSubject entity
 */
@Repository
public interface PubmedPersonalNameSubjectRepository extends JpaRepository<PubmedPersonalNameSubject, Long> {
}
