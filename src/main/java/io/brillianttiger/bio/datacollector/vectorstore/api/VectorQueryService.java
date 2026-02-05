package io.brillianttiger.bio.datacollector.vectorstore.api;

import io.brillianttiger.bio.datacollector.vectorstore.domain.PubmedArticleVector;

import java.util.List;
import java.util.Optional;

/**
 * 벡터 조회 서비스 인터페이스 / Vector Query Service Interface
 *
 * KR: 논문 벡터 데이터 조회 서비스
 * EN: Service for querying article vector data
 */
public interface VectorQueryService {

    /**
     * PMID 존재 여부 확인 / Check if vector exists by PMID
     *
     * @param pmid PubMed ID
     * @return 존재 여부 / Existence
     */
    boolean existsByPmid(Long pmid);

    /**
     * 전체 벡터 개수 / Count total vectors
     *
     * @return 벡터 개수 / Number of vectors
     */
    long count();

    /**
     * PMID로 벡터 조회 / Find vector by PMID
     *
     * @param pmid PubMed ID
     * @return 벡터 엔티티 / Vector entity
     */
    Optional<PubmedArticleVector> findByPmid(Long pmid);

    /**
     * 모든 벡터 조회 / Find all vectors
     *
     * KR: 벡터화 작업에서 사용하기 위한 전체 벡터 조회
     * EN: Retrieve all vectors for processing
     *
     * @return 벡터 목록 / List of vectors
     */
    List<PubmedArticleVector> findAll();
}
