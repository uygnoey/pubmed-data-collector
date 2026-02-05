package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * PubMed 저자 소속 데이터 전송 객체 / PubMed author affiliation data transfer object
 *
 * KR: 모듈 간 저자 소속 데이터 전달을 위한 공개 API DTO
 * EN: Public API DTO for transferring author affiliation data between modules
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedAuthorAffiliationDto {
    private String affiliation;
    private Integer affiliationOrder;
}
