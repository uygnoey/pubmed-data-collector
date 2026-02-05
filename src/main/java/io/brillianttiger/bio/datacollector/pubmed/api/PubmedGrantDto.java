package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PubmedGrantDto {
    private String grantId;
    private String acronym;
    private String agency;
    private String country;
    private Integer grantOrder;
}
