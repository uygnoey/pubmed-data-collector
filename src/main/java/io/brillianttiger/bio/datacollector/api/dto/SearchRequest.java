package io.brillianttiger.bio.datacollector.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 벡터 검색 요청 DTO / Vector Search Request DTO
 *
 * KR: 자연어 쿼리 기반 유사 논문 검색 요청
 * EN: Similar article search request based on natural language query
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "벡터 검색 요청 / Vector search request")
public class SearchRequest {

    /**
     * 검색 쿼리 / Search query
     */
    @Schema(
            description = "자연어 검색 쿼리 / Natural language search query",
            example = "CRISPR gene editing in cancer therapy"
    )
    private String query;

    /**
     * MeSH Term 필터 (선택사항) / MeSH term filter (optional)
     */
    @Schema(
            description = "MeSH 용어 필터 (선택사항) / MeSH term filter (optional)",
            example = "CRISPR-Cas Systems",
            nullable = true
    )
    private String meshTerm;

    /**
     * 검색 결과 개수 / Number of results
     */
    @Schema(
            description = "검색 결과 개수 / Number of results",
            example = "10",
            defaultValue = "10"
    )
    private Integer topK;

    public int getTopK() {
        return topK != null ? topK : 10;
    }
}
