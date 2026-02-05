package io.brillianttiger.bio.datacollector.pubmed.api;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticle;
import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedMeshHeading;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * PubMed 논문 조회 서비스 인터페이스 / PubMed Article Query Service Interface
 *
 * KR: PubMed 논문 데이터 조회 서비스
 * EN: Service for querying PubMed article data
 */
public interface PubmedQueryService {

    /**
     * PMID로 논문 조회 / Find article by PMID
     *
     * @param pmid PubMed ID
     * @return 논문 정보 / Article information
     */
    Optional<PubmedArticle> findById(Long pmid);

    /**
     * 모든 논문 조회 (페이징) / Find all articles (paginated)
     *
     * @param pageable 페이징 정보 / Pagination information
     * @return 논문 페이지 / Page of articles
     */
    Page<PubmedArticle> findAll(Pageable pageable);

    /**
     * PMID 존재 여부 확인 / Check if PMID exists
     *
     * @param pmid PubMed ID
     * @return 존재 여부 / Existence
     */
    boolean existsById(Long pmid);

    /**
     * 전체 논문 개수 / Count total articles
     *
     * @return 논문 개수 / Number of articles
     */
    long count();

    /**
     * PMID로 MeSH Heading 조회 / Find MeSH headings by PMID
     *
     * @param pmid PubMed ID
     * @return MeSH Heading 목록 / List of MeSH headings
     */
    List<PubmedMeshHeading> findMeshHeadingsByPmid(Long pmid);

    /**
     * 모든 논문 조회 (벡터화용) / Find all articles (for vectorization)
     *
     * KR: 벡터화 작업에서 사용하기 위한 전체 논문 조회
     * EN: Retrieve all articles for vectorization processing
     *
     * @return 논문 목록 / List of articles
     */
    List<PubmedArticle> findAllArticles();
}
