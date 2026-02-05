package io.brillianttiger.bio.datacollector.vectorstore.repository;

import io.brillianttiger.bio.datacollector.vectorstore.domain.PubmedArticleVector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * PubMed 논문 벡터 Repository / PubMed Article Vector Repository
 *
 * KR: 벡터 저장소 데이터 액세스 레이어
 * EN: Vector store data access layer
 */
@Repository
public interface PubmedArticleVectorRepository extends JpaRepository<PubmedArticleVector, Long> {

    /**
     * PMID로 벡터 조회 / Find vector by PMID
     *
     * @param pmid PubMed ID
     * @return 벡터 엔티티 / Vector entity
     */
    Optional<PubmedArticleVector> findByPmid(Long pmid);

    /**
     * PMID 존재 여부 확인 / Check if PMID exists
     *
     * @param pmid PubMed ID
     * @return 존재 여부 / Existence
     */
    boolean existsByPmid(Long pmid);

    /**
     * MeSH Term으로 필터링된 벡터 조회 / Find vectors filtered by MeSH term
     *
     * KR: 특정 MeSH Term을 포함하는 논문 벡터 조회
     * EN: Find article vectors containing specific MeSH term
     *
     * @param meshTerm MeSH 용어 / MeSH term
     * @return 벡터 목록 / List of vectors
     */
    @Query(value = "SELECT * FROM pubmed_article_vectors " +
            "WHERE :meshTerm = ANY(mesh_terms)",
            nativeQuery = true)
    List<PubmedArticleVector> findByMeshTerm(@Param("meshTerm") String meshTerm);

    /**
     * 복수 MeSH Terms로 필터링 / Filter by multiple MeSH terms
     *
     * KR: 여러 MeSH Term 중 하나라도 포함하는 논문 벡터 조회
     * EN: Find article vectors containing any of the MeSH terms
     *
     * @param meshTerms MeSH 용어 배열 / Array of MeSH terms
     * @return 벡터 목록 / List of vectors
     */
    @Query(value = "SELECT * FROM pubmed_article_vectors " +
            "WHERE mesh_terms && CAST(:meshTerms AS TEXT[])",
            nativeQuery = true)
    List<PubmedArticleVector> findByAnyMeshTerms(@Param("meshTerms") String[] meshTerms);

    /**
     * 벡터 유사도 검색 (MeSH Term 필터링 포함) / Vector similarity search with MeSH filtering
     *
     * KR: 특정 MeSH Term을 포함하고 쿼리 벡터와 유사한 논문 검색
     * EN: Search similar articles with MeSH term filtering
     *
     * @param queryEmbedding 쿼리 벡터 / Query embedding vector
     * @param meshTerm MeSH 용어 / MeSH term
     * @param limit 결과 개수 / Number of results
     * @return 유사 논문 목록 / List of similar articles
     */
    @Query(value = "SELECT *, (embedding <=> CAST(:queryEmbedding AS vector)) AS distance " +
            "FROM pubmed_article_vectors " +
            "WHERE :meshTerm = ANY(mesh_terms) " +
            "ORDER BY embedding <=> CAST(:queryEmbedding AS vector) " +
            "LIMIT :limit",
            nativeQuery = true)
    List<PubmedArticleVector> findSimilarByMeshTerm(
            @Param("queryEmbedding") String queryEmbedding,
            @Param("meshTerm") String meshTerm,
            @Param("limit") int limit
    );

    /**
     * 벡터 유사도 검색 (필터 없음) / Vector similarity search without filters
     *
     * KR: 쿼리 벡터와 가장 유사한 논문 검색
     * EN: Search most similar articles to query vector
     *
     * @param queryEmbedding 쿼리 벡터 / Query embedding vector
     * @param limit 결과 개수 / Number of results
     * @return 유사 논문 목록 / List of similar articles
     */
    @Query(value = "SELECT *, (embedding <=> CAST(:queryEmbedding AS vector)) AS distance " +
            "FROM pubmed_article_vectors " +
            "ORDER BY embedding <=> CAST(:queryEmbedding AS vector) " +
            "LIMIT :limit",
            nativeQuery = true)
    List<PubmedArticleVector> findSimilar(
            @Param("queryEmbedding") String queryEmbedding,
            @Param("limit") int limit
    );

    /**
     * 연도별 벡터 조회 / Find vectors by publication year
     *
     * @param year 출판 연도 / Publication year
     * @return 벡터 목록 / List of vectors
     */
    List<PubmedArticleVector> findByPubYear(Integer year);

    /**
     * 임베딩 모델별 벡터 조회 / Find vectors by embedding model
     *
     * @param embeddingModel 임베딩 모델명 / Embedding model name
     * @return 벡터 목록 / List of vectors
     */
    List<PubmedArticleVector> findByEmbeddingModel(String embeddingModel);

    /**
     * 전체 벡터 개수 조회 / Count total vectors
     *
     * @return 벡터 개수 / Number of vectors
     */
    @Query("SELECT COUNT(v) FROM PubmedArticleVector v")
    long countAllVectors();

    /**
     * MeSH Term별 벡터 개수 조회 / Count vectors by MeSH term
     *
     * @param meshTerm MeSH 용어 / MeSH term
     * @return 벡터 개수 / Number of vectors
     */
    @Query(value = "SELECT COUNT(*) FROM pubmed_article_vectors " +
            "WHERE :meshTerm = ANY(mesh_terms)",
            nativeQuery = true)
    long countByMeshTerm(@Param("meshTerm") String meshTerm);
}
