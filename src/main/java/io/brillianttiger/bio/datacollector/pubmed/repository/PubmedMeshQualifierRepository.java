package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedMeshQualifier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * PubmedMeshQualifier Repository
 * KR: PubmedMeshQualifier 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedMeshQualifier entity
 */
@Repository
public interface PubmedMeshQualifierRepository extends JpaRepository<PubmedMeshQualifier, Long> {
}
