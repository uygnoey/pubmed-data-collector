package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.*;
import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PubmedArticleDateDto {
    private String dateType;
    private LocalDate date;
    private Integer year;
    private Integer month;
    private Integer day;
}
