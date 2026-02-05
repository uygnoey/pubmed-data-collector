package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * PubMed MeSH Qualifier DTO
 *
 * KR: MeSH 한정어 데이터 전송 객체
 * EN: MeSH Qualifier data transfer object
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedMeshQualifierDto {

    /**
     * Qualifier Name (한정어명) / Qualifier Name
     */
    private String qualifierName;

    /**
     * Qualifier UI (고유 식별자) / Qualifier UI
     */
    private String qualifierUI;

    /**
     * Major Topic 여부 / Major Topic Y/N
     */
    private Boolean majorTopicYN;

    /**
     * Qualifier 순서 / Qualifier Order
     */
    private Integer qualifierOrder;
}
