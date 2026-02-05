package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PubmedReferenceDto {
    private String citation;
    private Integer referenceOrder;
    private List<PubmedReferenceArticleIdDto> articleIds;
}
