package io.brillianttiger.bio.datacollector.vectorstore.api;

import io.brillianttiger.bio.datacollector.vectorstore.domain.PubmedArticleVector;

import java.util.List;

/**
 * 벡터 저장소 서비스 인터페이스 / Vector Store Service Interface
 *
 * KR: 논문 벡터 저장 및 검색 서비스
 * EN: Service for storing and searching article vectors
 */
public interface VectorStoreService {

    /**
     * 논문 벡터 저장 / Store article vector
     *
     * @param vector 벡터 엔티티 / Vector entity
     * @return 저장된 벡터 / Saved vector
     */
    PubmedArticleVector save(PubmedArticleVector vector);

    /**
     * 논문 벡터 배치 저장 / Batch save article vectors
     *
     * @param vectors 벡터 엔티티 목록 / List of vector entities
     * @return 저장된 벡터 목록 / List of saved vectors
     */
    List<PubmedArticleVector> saveAll(List<PubmedArticleVector> vectors);

    /**
     * 유사 논문 검색 (MeSH Term 필터 포함) / Search similar articles with MeSH filter
     *
     * @param queryText 검색 쿼리 텍스트 / Query text
     * @param meshTerm MeSH 용어 필터 / MeSH term filter
     * @param topK 결과 개수 / Number of results
     * @return 유사 논문 목록 / List of similar articles
     */
    List<PubmedArticleVector> searchSimilarWithMeshFilter(String queryText, String meshTerm, int topK);

    /**
     * 유사 논문 검색 (필터 없음) / Search similar articles without filter
     *
     * @param queryText 검색 쿼리 텍스트 / Query text
     * @param topK 결과 개수 / Number of results
     * @return 유사 논문 목록 / List of similar articles
     */
    List<PubmedArticleVector> searchSimilar(String queryText, int topK);

    /**
     * PMID로 벡터 조회 / Find vector by PMID
     *
     * @param pmid PubMed ID
     * @return 벡터 엔티티 / Vector entity
     */
    PubmedArticleVector findByPmid(Long pmid);

    /**
     * PMID 존재 여부 확인 / Check if vector exists by PMID
     *
     * @param pmid PubMed ID
     * @return 존재 여부 / Existence
     */
    boolean existsByPmid(Long pmid);
}
