package io.brillianttiger.bio.datacollector.pubmed.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * PubMed Article 핵심 정보 (Aggregate Root)
 * KR: PubMed 논문의 핵심 메타데이터
 * EN: Core PubMed article metadata
 */
@Entity
@Table(name = "pubmed_article")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PubmedArticle {

    @Id
    @Column(name = "pmid", nullable = false)
    private Long pmid;

    @Column(name = "pmid_version")
    private Integer pmidVersion;

    // MedlineCitation attributes
    @Column(name = "citation_owner", length = 20)
    private String citationOwner;

    @Column(name = "citation_status", nullable = false, length = 50)
    private String citationStatus;

    @Column(name = "version_id", length = 50)
    private String versionId;

    @Column(name = "version_date", length = 50)
    private String versionDate;

    @Column(name = "indexing_method", length = 100)
    private String indexingMethod;

    // Article attributes
    @Column(name = "pub_model", nullable = false, length = 50)
    private String pubModel;

    // Article Core Fields
    @Column(name = "article_title", nullable = false, columnDefinition = "TEXT")
    private String articleTitle;

    @Column(name = "vernacular_title", columnDefinition = "TEXT")
    private String vernacularTitle;

    // Abstract
    @Column(name = "abstract_text", columnDefinition = "TEXT")
    private String abstractText;

    @Column(name = "abstract_copyright", columnDefinition = "TEXT")
    private String abstractCopyright;

    // Pagination
    @Column(name = "start_page", length = 50)
    private String startPage;

    @Column(name = "end_page", length = 50)
    private String endPage;

    @Column(name = "medline_pgn", length = 200)
    private String medlinePgn;

    // Language
    @Column(name = "primary_language", length = 10)
    private String primaryLanguage;

    // Dates from MedlineCitation
    @Column(name = "date_completed")
    private LocalDate dateCompleted;

    @Column(name = "date_completed_year")
    private Integer dateCompletedYear;

    @Column(name = "date_completed_month")
    private Integer dateCompletedMonth;

    @Column(name = "date_completed_day")
    private Integer dateCompletedDay;

    @Column(name = "date_revised")
    private LocalDate dateRevised;

    @Column(name = "date_revised_year")
    private Integer dateRevisedYear;

    @Column(name = "date_revised_month")
    private Integer dateRevisedMonth;

    @Column(name = "date_revised_day")
    private Integer dateRevisedDay;

    // Journal Information
    @Column(name = "journal_issn", length = 20)
    private String journalIssn;

    @Column(name = "journal_issn_type", length = 20)
    private String journalIssnType;

    @Column(name = "journal_title", length = 500)
    private String journalTitle;

    @Column(name = "journal_iso_abbreviation", length = 200)
    private String journalIsoAbbreviation;

    @Column(name = "journal_cited_medium", length = 20)
    private String journalCitedMedium;

    // JournalIssue
    @Column(name = "journal_volume", length = 100)
    private String journalVolume;

    @Column(name = "journal_issue", length = 100)
    private String journalIssue;

    @Column(name = "journal_pub_date")
    private LocalDate journalPubDate;

    @Column(name = "journal_pub_year")
    private Integer journalPubYear;

    @Column(name = "journal_pub_month")
    private Integer journalPubMonth;

    @Column(name = "journal_pub_day")
    private Integer journalPubDay;

    @Column(name = "journal_pub_season", length = 50)
    private String journalPubSeason;

    @Column(name = "journal_medline_date", length = 100)
    private String journalMedlineDate;

    // MedlineJournalInfo
    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "medline_ta", length = 500)
    private String medlineTa;

    @Column(name = "nlm_unique_id", length = 50)
    private String nlmUniqueId;

    @Column(name = "issn_linking", length = 20)
    private String issnLinking;

    // Reference Count
    @Column(name = "number_of_references")
    private Integer numberOfReferences;

    // COI Statement
    @Column(name = "coi_statement", columnDefinition = "TEXT")
    private String coiStatement;

    // Relationships
    // KR: MeSH 용어 목록 (지연 로딩, 읽기 전용)
    // EN: MeSH headings list (lazy loading, read-only)
    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "pmid", referencedColumnName = "pmid", insertable = false, updatable = false)
    @Builder.Default
    private List<PubmedMeshHeading> meshHeadings = new ArrayList<>();

    // KR: 저자 목록 (지연 로딩, 읽기 전용)
    // EN: Authors list (lazy loading, read-only)
    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "pmid", referencedColumnName = "pmid", insertable = false, updatable = false)
    @Builder.Default
    private List<PubmedAuthor> authors = new ArrayList<>();

    // Timestamps
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
