package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * PubMed 저자 데이터 전송 객체 / PubMed author data transfer object
 *
 * KR: 모듈 간 저자 데이터 전달을 위한 공개 API DTO
 * EN: Public API DTO for transferring author data between modules
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedAuthorDto {
    private String lastName;
    private String foreName;
    private String firstName;
    private String middleName;
    private String initials;
    private String suffix;
    private String collectiveName;
    private Boolean validYn;
    private Boolean equalContrib;
    private Integer authorOrder;

    private List<PubmedAuthorAffiliationDto> affiliations;
    private List<PubmedAuthorIdentifierDto> identifiers;
}
