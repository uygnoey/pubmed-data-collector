package io.brillianttiger.bio.datacollector.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 벡터 검색 요청 DTO / Vector Search Request DTO
 *
 * KR: 유사 논문 검색을 위한 요청 객체
 * EN: Request object for similar article search
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VectorSearchRequest {

    /**
     * 검색 쿼리 텍스트 / Search query text
     */
    private String query;

    /**
     * MeSH Term 필터 (선택사항) / MeSH term filter (optional)
     */
    private String meshTerm;

    /**
     * 복수 MeSH Terms 필터 (선택사항) / Multiple MeSH terms filter (optional)
     */
    private List<String> meshTerms;

    /**
     * 결과 개수 (기본: 10) / Number of results (default: 10)
     */
    @Builder.Default
    private Integer topK = 10;

    /**
     * 출판 연도 시작 (선택사항) / Publication year from (optional)
     */
    private Integer yearFrom;

    /**
     * 출판 연도 종료 (선택사항) / Publication year to (optional)
     */
    private Integer yearTo;

    /**
     * 언어 필터 (선택사항) / Language filter (optional)
     */
    private String language;
}
