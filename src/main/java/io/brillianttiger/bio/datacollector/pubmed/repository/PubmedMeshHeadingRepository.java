package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedMeshHeading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * PubmedMeshHeading Repository
 * KR: PubmedMeshHeading 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedMeshHeading entity
 */
@Repository
public interface PubmedMeshHeadingRepository extends JpaRepository<PubmedMeshHeading, Long> {
    /**
     * PMID로 MeSH Heading 조회 / Find MeSH headings by PMID
     *
     * @param pmid PubMed ID
     * @return MeSH Heading 리스트 / List of MeSH headings
     */
    List<PubmedMeshHeading> findByPmid(Long pmid);
}
