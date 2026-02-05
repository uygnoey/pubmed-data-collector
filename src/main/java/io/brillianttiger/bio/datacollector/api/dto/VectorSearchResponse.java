package io.brillianttiger.bio.datacollector.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 벡터 검색 응답 DTO / Vector Search Response DTO
 *
 * KR: 유사 논문 검색 결과 응답
 * EN: Similar article search result response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VectorSearchResponse {

    /**
     * 검색 쿼리 / Search query
     */
    private String query;

    /**
     * 적용된 MeSH 필터 / Applied MeSH filter
     */
    private String meshFilter;

    /**
     * 검색 결과 개수 / Number of results
     */
    private Integer total Hits;

    /**
     * 검색 결과 논문 목록 / List of result articles
     */
    private List<ArticleSearchResult> articles;

    /**
     * 검색 소요 시간 (ms) / Search time (ms)
     */
    private Long searchTimeMs;

    /**
     * 논문 검색 결과 / Article search result
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticleSearchResult {
        private Long pmid;
        private String title;
        private String abstractText;
        private List<String> meshTerms;
        private Integer pubYear;
        private String journalTitle;
        private String language;
        private Float similarityScore;  // 유사도 점수 (0-1)
    }
}
