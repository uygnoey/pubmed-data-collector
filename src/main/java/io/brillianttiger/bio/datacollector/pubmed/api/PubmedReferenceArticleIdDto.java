package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PubmedReferenceArticleIdDto {
    private String idType;
    private String idValue;
}
