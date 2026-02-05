package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PubmedPublicationTypeDto {
    private String publicationType;
    private String publicationTypeUI;
    private Integer publicationTypeOrder;
}
