package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * PubMed 저자 식별자 데이터 전송 객체 / PubMed author identifier data transfer object
 *
 * KR: 모듈 간 저자 식별자 데이터 전달을 위한 공개 API DTO
 * EN: Public API DTO for transferring author identifier data between modules
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedAuthorIdentifierDto {
    private String source;
    private String identifier;
}
