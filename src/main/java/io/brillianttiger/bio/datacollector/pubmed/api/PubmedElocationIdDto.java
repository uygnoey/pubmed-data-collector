package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PubmedElocationIdDto {
    private String eIdType;  // doi, pii, etc.
    private String validYN;
    private String eLocationId;
}
