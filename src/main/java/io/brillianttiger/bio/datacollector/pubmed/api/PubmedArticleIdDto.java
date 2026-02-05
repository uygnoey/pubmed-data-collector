package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PubmedArticleIdDto {
    private String idType;  // pubmed, pmc, doi, pii, etc.
    private String idValue;
}
