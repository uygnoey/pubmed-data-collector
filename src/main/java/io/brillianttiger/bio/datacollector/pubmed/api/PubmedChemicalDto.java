package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PubmedChemicalDto {
    private String registryNumber;
    private String nameOfSubstance;
    private String substanceUI;
    private Integer chemicalOrder;
}
