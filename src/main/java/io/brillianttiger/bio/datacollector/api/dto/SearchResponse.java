package io.brillianttiger.bio.datacollector.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 벡터 검색 응답 DTO / Vector Search Response DTO
 *
 * KR: 유사 논문 검색 결과
 * EN: Similar article search results
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "벡터 검색 응답 / Vector search response")
public class SearchResponse {

    /**
     * 검색 쿼리 / Search query
     */
    @Schema(description = "검색 쿼리 / Search query")
    private String query;

    /**
     * MeSH 필터 / MeSH filter
     */
    @Schema(description = "MeSH 필터 (적용된 경우) / MeSH filter (if applied)", nullable = true)
    private String meshFilter;

    /**
     * 검색 결과 개수 / Total hits
     */
    @Schema(description = "검색 결과 개수 / Total hits")
    private int totalHits;

    /**
     * 유사 논문 목록 / Similar articles
     */
    @Schema(description = "유사 논문 목록 / Similar articles")
    private List<SimilarArticle> articles;

    /**
     * 검색 소요 시간 (밀리초) / Search time in milliseconds
     */
    @Schema(description = "검색 소요 시간 (밀리초) / Search time in milliseconds")
    private Long searchTimeMs;

    /**
     * 유사 논문 정보 / Similar article information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "유사 논문 정보 / Similar article information")
    public static class SimilarArticle {

        /**
         * PubMed ID
         */
        @Schema(description = "PubMed ID")
        private Long pmid;

        /**
         * 논문 제목 / Article title
         */
        @Schema(description = "논문 제목 / Article title")
        private String title;

        /**
         * 초록 / Abstract
         */
        @Schema(description = "초록 / Abstract", nullable = true)
        private String abstractText;

        /**
         * MeSH 용어 목록 / MeSH terms
         */
        @Schema(description = "MeSH 용어 목록 / MeSH terms")
        private List<String> meshTerms;

        /**
         * 출판 연도 / Publication year
         */
        @Schema(description = "출판 연도 / Publication year", nullable = true)
        private Integer pubYear;

        /**
         * 저널명 / Journal title
         */
        @Schema(description = "저널명 / Journal title", nullable = true)
        private String journalTitle;

        /**
         * 언어 / Language
         */
        @Schema(description = "언어 / Language", nullable = true)
        private String language;

        /**
         * 유사도 점수 (0-1) / Similarity score (0-1)
         */
        @Schema(description = "유사도 점수 (0-1) / Similarity score (0-1)")
        private Double similarityScore;
    }
}
