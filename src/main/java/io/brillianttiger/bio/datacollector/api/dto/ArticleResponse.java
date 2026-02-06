package io.brillianttiger.bio.datacollector.api.dto;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticle;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 논문 조회 응답 DTO / Article Query Response DTO
 *
 * KR: PubMed 논문 상세 정보 응답
 * EN: PubMed article detail information response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleResponse {

    /**
     * PubMed ID
     */
    private Long pmid;

    /**
     * 논문 제목 / Article title
     */
    private String title;

    /**
     * 초록 / Abstract
     */
    private String abstractText;

    /**
     * 저자 목록 / Authors
     */
    private List<String> authors;

    /**
     * MeSH 용어 목록 / MeSH terms
     */
    private List<String> meshTerms;

    /**
     * 출판 연도 / Publication year
     */
    private Integer pubYear;

    /**
     * 출판 월 / Publication month
     */
    private Integer pubMonth;

    /**
     * 출판 일 / Publication day
     */
    private Integer pubDay;

    /**
     * 저널명 / Journal title
     */
    private String journalTitle;

    /**
     * ISSN
     */
    private String journalIssn;

    /**
     * Volume
     */
    private String volume;

    /**
     * Issue
     */
    private String issue;

    /**
     * 페이지 / Pagination
     */
    private String pagination;

    /**
     * 언어 / Language
     */
    private String language;

    /**
     * DOI
     */
    private String doi;

    /**
     * PMC ID
     */
    private String pmcId;

    /**
     * 논문 타입 / Publication type
     */
    private String publicationType;

    /**
     * 국가 / Country
     */
    private String country;

    /**
     * PubMed Article 엔티티로부터 DTO 생성 / Create DTO from PubMed Article entity
     *
     * @param article PubMed 논문 엔티티 / PubMed article entity
     * @return 논문 응답 DTO / Article response DTO
     */
    public static ArticleResponse from(PubmedArticle article) {
        return ArticleResponse.builder()
                .pmid(article.getPmid())
                .title(article.getArticleTitle())
                .abstractText(article.getAbstractText())
                .authors(List.of()) // TODO: Load from PubmedAuthor entity
                .meshTerms(List.of()) // TODO: Load from PubmedMeshHeading entity
                .pubYear(article.getJournalPubYear())
                .pubMonth(article.getJournalPubMonth())
                .pubDay(article.getJournalPubDay())
                .journalTitle(article.getJournalTitle())
                .journalIssn(article.getJournalIssn())
                .volume(article.getJournalVolume())
                .issue(article.getJournalIssue())
                .pagination(buildPagination(article))
                .language(article.getPrimaryLanguage())
                .doi(null) // TODO: Load from ArticleId entity
                .pmcId(null) // TODO: Load from ArticleId entity
                .publicationType(article.getPubModel())
                .country(article.getCountry())
                .build();
    }

    /**
     * 페이지 정보 조합 / Build pagination string
     */
    private static String buildPagination(PubmedArticle article) {
        String start = article.getStartPage();
        String end = article.getEndPage();
        String medlinePgn = article.getMedlinePgn();

        if (medlinePgn != null) {
            return medlinePgn;
        } else if (start != null && end != null) {
            return start + "-" + end;
        } else if (start != null) {
            return start;
        }
        return null;
    }

}
