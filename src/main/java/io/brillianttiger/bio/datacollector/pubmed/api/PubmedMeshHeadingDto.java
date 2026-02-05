package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * PubMed MeSH Heading DTO
 *
 * KR: MeSH 주제 표제어 데이터 전송 객체
 * EN: MeSH (Medical Subject Headings) data transfer object
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedMeshHeadingDto {

    /**
     * Descriptor Name (주제어) / Descriptor Name
     */
    private String descriptorName;

    /**
     * Descriptor UI (고유 식별자) / Descriptor UI
     */
    private String descriptorUI;

    /**
     * Major Topic 여부 / Major Topic Y/N
     */
    private Boolean majorTopicYN;

    /**
     * MeSH Heading 순서 / MeSH Heading Order
     */
    private Integer meshOrder;

    /**
     * Qualifiers (한정어) / Qualifiers
     */
    private List<PubmedMeshQualifierDto> qualifiers;
}
