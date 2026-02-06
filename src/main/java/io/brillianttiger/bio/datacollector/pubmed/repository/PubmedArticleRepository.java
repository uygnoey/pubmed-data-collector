package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

/**
 * PubmedArticle Repository
 * KR: PubmedArticle 엔티티 데이터 접근 인터페이스
 * EN: Data access interface for PubmedArticle entity
 */
@Repository
public interface PubmedArticleRepository extends JpaRepository<PubmedArticle, Long> {

    /**
     * 키워드로 논문 검색 / Search articles by keyword
     *
     * KR: 제목 또는 초록에서 키워드 검색 (대소문자 무시)
     * EN: Search keyword in title or abstract (case-insensitive)
     *
     * @param keyword 검색 키워드 / Search keyword
     * @param pageable 페이징 정보 / Pagination information
     * @return 검색 결과 / Search results
     */
    @Query("SELECT a FROM PubmedArticle a " +
            "WHERE LOWER(a.articleTitle) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(a.abstractText) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<PubmedArticle> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * MeSH Term으로 논문 조회 / Find articles by MeSH term
     *
     * @param meshTerm MeSH 용어 / MeSH term
     * @param pageable 페이징 정보 / Pagination information
     * @return 논문 페이지 / Page of articles
     */
    @Query("SELECT DISTINCT a FROM PubmedArticle a " +
            "JOIN a.meshHeadings m " +
            "WHERE m.descriptorName = :meshTerm")
    Page<PubmedArticle> findByMeshTerm(@Param("meshTerm") String meshTerm, Pageable pageable);

    /**
     * 특정 시간 이후 생성된 논문 개수 / Count articles created after specific time
     *
     * @param dateTime 기준 시간 / Reference time
     * @return 논문 개수 / Number of articles
     */
    long countByCreatedAtAfter(LocalDateTime dateTime);
}
