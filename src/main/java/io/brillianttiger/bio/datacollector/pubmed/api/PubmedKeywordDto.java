package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * PubMed Keyword DTO
 *
 * KR: 키워드 데이터 전송 객체
 * EN: Keyword data transfer object
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedKeywordDto {

    /**
     * 키워드 / Keyword
     */
    private String keyword;

    /**
     * Major Topic 여부 / Major Topic Y/N
     */
    private Boolean majorTopicYN;

    /**
     * 키워드 순서 / Keyword Order
     */
    private Integer keywordOrder;
}
