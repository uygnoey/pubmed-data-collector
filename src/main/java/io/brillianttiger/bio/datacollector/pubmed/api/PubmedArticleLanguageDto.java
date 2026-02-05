package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PubmedArticleLanguageDto {
    private String language;
    private Integer languageOrder;
}
