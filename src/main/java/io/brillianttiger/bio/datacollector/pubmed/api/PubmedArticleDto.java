package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * PubMed 논문 데이터 전송 객체 / PubMed article data transfer object
 *
 * KR: 모듈 간 PubMed 논문 데이터 전달을 위한 공개 API DTO
 * EN: Public API DTO for transferring PubMed article data between modules
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedArticleDto {
    // PMID
    private Long pmid;
    private Integer pmidVersion;

    // MedlineCitation attributes / MedlineCitation 속성
    private String citationOwner;
    private String citationStatus;
    private String versionId;
    private String versionDate;
    private String indexingMethod;

    // Article attributes / Article 속성
    private String pubModel;

    // Article Core Fields / Article 핵심 필드
    private String articleTitle;
    private String vernacularTitle;

    // Abstract / 초록
    private String abstractText;
    private String abstractCopyright;

    // Pagination / 페이지네이션
    private String startPage;
    private String endPage;
    private String medlinePgn;

    // Language / 언어
    private String primaryLanguage;

    // Dates from MedlineCitation / MedlineCitation 날짜 정보
    private LocalDate dateCompleted;
    private Integer dateCompletedYear;
    private Integer dateCompletedMonth;
    private Integer dateCompletedDay;

    private LocalDate dateRevised;
    private Integer dateRevisedYear;
    private Integer dateRevisedMonth;
    private Integer dateRevisedDay;

    // Journal Information / 저널 정보
    private String journalIssn;
    private String journalIssnType;
    private String journalTitle;
    private String journalIsoAbbreviation;
    private String journalCitedMedium;

    // JournalIssue / 저널 이슈
    private String journalVolume;
    private String journalIssue;
    private LocalDate journalPubDate;
    private Integer journalPubYear;
    private Integer journalPubMonth;
    private Integer journalPubDay;
    private String journalPubSeason;
    private String journalMedlineDate;

    // MedlineJournalInfo / Medline 저널 정보
    private String country;
    private String medlineTa;
    private String nlmUniqueId;
    private String issnLinking;

    // Reference Count / 참고문헌 수
    private Integer numberOfReferences;

    // COI Statement / 이해충돌 선언
    private String coiStatement;

    // Child Entities / 자식 엔티티
    private List<PubmedAuthorDto> authors;
    private List<PubmedMeshHeadingDto> meshHeadings;
    private List<PubmedKeywordDto> keywords;
    private List<PubmedGrantDto> grants;
    private List<PubmedChemicalDto> chemicals;
    private List<PubmedPublicationTypeDto> publicationTypes;
    private List<PubmedArticleIdDto> articleIds;
    private List<PubmedReferenceDto> references;
    private List<PubmedAbstractSectionDto> abstractSections;
    private List<PubmedArticleDateDto> articleDates;
    private List<PubmedArticleLanguageDto> languages;
    private List<PubmedElocationIdDto> elocationIds;
}
