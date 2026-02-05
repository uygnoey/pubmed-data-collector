package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PubmedAbstractSectionDto {
    private String label;
    private String nlmCategory;
    private String abstractText;
    private Integer sectionOrder;
}
