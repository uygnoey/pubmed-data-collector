package io.brillianttiger.bio.datacollector.batch.reader;

import io.brillianttiger.bio.datacollector.pubmed.api.*;
import io.brillianttiger.bio.parser.pubmed.parser.PubmedXmlParser;
import io.brillianttiger.bio.parser.pubmed.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemReader;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * PubMed XML ItemReader
 *
 * KR: PubMed XML 파일을 읽어서 DTO로 변환하는 Reader
 * EN: Reader that reads PubMed XML files and converts to DTOs
 */
@Slf4j
@Component
public class PubmedXmlItemReader implements ItemReader<PubmedArticleDto> {

    private final PubmedXmlParser parser;
    private Iterator<Path> fileIterator;
    private Iterator<PubmedArticleDto> articleIterator;

    public PubmedXmlItemReader() {
        this.parser = new PubmedXmlParser();
    }

    /**
     * 파일 목록 설정 / Set file list
     *
     * KR: 읽을 XML 파일 목록을 설정
     * EN: Set the list of XML files to read
     *
     * @param files XML 파일 경로 리스트 / List of XML file paths
     */
    public void setFiles(List<Path> files) {
        this.fileIterator = files.iterator();
        this.articleIterator = null;
        log.info("Set {} files to read", files.size());
    }

    @Override
    public PubmedArticleDto read() throws Exception {
        // 현재 파일의 article이 남아있으면 반환 / Return article if current file has remaining articles
        if (articleIterator != null && articleIterator.hasNext()) {
            return articleIterator.next();
        }

        // 다음 파일로 이동 / Move to next file
        while (fileIterator != null && fileIterator.hasNext()) {
            Path nextFile = fileIterator.next();
            log.info("Reading file: {}", nextFile);

            try {
                // pubmed-parser로 XML 파싱 / Parse XML with pubmed-parser
                List<PubmedArticleDto> dtos = parseXmlFile(nextFile);

                articleIterator = dtos.iterator();
                log.info("Parsed {} articles from {}", dtos.size(), nextFile);

                return articleIterator.hasNext() ? articleIterator.next() : null;

            } catch (Exception e) {
                log.error("Failed to parse file: {} - Skipping and continuing to next file", nextFile, e);
                // Skip failed file and continue to next file
                // Do not throw exception - continue processing
            }
        }

        // 더 이상 읽을 파일이 없음 / No more files to read
        return null;
    }

    /**
     * XML 파일 파싱 / Parse XML file
     *
     * KR: pubmed-parser 라이브러리로 XML을 파싱하고 DTO로 변환
     * EN: Parse XML with pubmed-parser library and convert to DTOs
     *
     * @param xmlFile XML 파일 경로 / XML file path
     * @return DTO 리스트 / List of DTOs
     */
    private List<PubmedArticleDto> parseXmlFile(Path xmlFile) throws Exception {
        List<PubmedArticleDto> dtos = new ArrayList<>();

        // Stream 방식으로 파싱 (메모리 효율적) / Parse with streaming (memory efficient)
        parser.parseStream(xmlFile, parsedArticle -> {
            try {
                PubmedArticleDto dto = convertToDto(parsedArticle);
                if (dto != null) {
                    dtos.add(dto);
                }
            } catch (Exception e) {
                log.error("Failed to convert article: PMID={}", parsedArticle.getMedlineCitation().getPmid(), e);
            }
        });

        return dtos;
    }

    /**
     * Parser 모델을 DTO로 변환 / Convert parser model to DTO
     *
     * KR: pubmed-parser의 모델을 DTO로 변환
     * EN: Convert pubmed-parser model to DTO
     *
     * @param source Parser 모델 / Parser model
     * @return DTO
     */
    private PubmedArticleDto convertToDto(io.brillianttiger.bio.parser.pubmed.model.PubmedArticle source) {
        if (source == null || source.getMedlineCitation() == null) {
            return null;
        }

        var medlineCitation = source.getMedlineCitation();
        var article = medlineCitation.getArticle();
        var pubmedData = source.getPubmedData();

        if (article == null) {
            return null;
        }

        // PMID 추출 / Extract PMID
        Long pmid = null;
        Integer pmidVersion = null;
        if (medlineCitation.getPmid() != null) {
            if (medlineCitation.getPmid().getValue() != null) {
                pmid = Long.parseLong(medlineCitation.getPmid().getValue());
            }
            if (medlineCitation.getPmid().getVersion() != null) {
                try {
                    pmidVersion = Integer.parseInt(medlineCitation.getPmid().getVersion());
                } catch (NumberFormatException e) {
                    log.warn("Invalid PMID version: {}", medlineCitation.getPmid().getVersion());
                }
            }
        }

        // MedlineCitation 속성 / MedlineCitation attributes
        String citationOwner = medlineCitation.getOwner() != null ? medlineCitation.getOwner().name() : null;
        String citationStatus = medlineCitation.getStatus() != null ? medlineCitation.getStatus().name() : null;
        String versionId = medlineCitation.getVersionID();
        String versionDate = medlineCitation.getVersionDate();
        String indexingMethod = medlineCitation.getIndexingMethod() != null ? medlineCitation.getIndexingMethod().name() : null;

        // Article Title 추출 / Extract article title
        String articleTitle = null;
        String vernacularTitle = null;
        if (article.getArticleTitle() != null) {
            articleTitle = article.getArticleTitle().getValue();
        }
        if (article.getVernacularTitle() != null) {
            vernacularTitle = article.getVernacularTitle().getValue();
        }

        // Abstract 추출 / Extract abstract
        String abstractText = null;
        String abstractCopyright = null;
        if (article.getAbstractInfo() != null) {
            if (article.getAbstractInfo().getAbstractTexts() != null) {
                abstractText = article.getAbstractInfo().getAbstractTexts().stream()
                        .filter(at -> at.getValue() != null)
                        .map(at -> at.getValue())
                        .reduce((a, b) -> a + "\n" + b)
                        .orElse(null);
            }
            if (article.getAbstractInfo().getCopyrightInformation() != null) {
                abstractCopyright = article.getAbstractInfo().getCopyrightInformation().getValue();
            }
        }

        // Pagination 추출 / Extract pagination
        String startPage = null;
        String endPage = null;
        String medlinePgn = null;
        if (article.getPagination() != null) {
            if (article.getPagination().getStartPage() != null) {
                startPage = article.getPagination().getStartPage().getValue();
            }
            if (article.getPagination().getEndPage() != null) {
                endPage = article.getPagination().getEndPage().getValue();
            }
            if (article.getPagination().getMedlinePgn() != null) {
                medlinePgn = article.getPagination().getMedlinePgn().getValue();
            }
        }

        // Language 추출 / Extract language
        String primaryLanguage = null;
        if (article.getLanguages() != null && !article.getLanguages().isEmpty()) {
            var lang = article.getLanguages().get(0);
            primaryLanguage = lang != null ? lang.getValue() : null;
        }

        // PubModel 추출 / Extract pub model
        String pubModel = article.getPubModel() != null ? article.getPubModel().name() : null;

        // DateCompleted 추출 / Extract date completed
        java.time.LocalDate dateCompleted = null;
        Integer dateCompletedYear = null;
        Integer dateCompletedMonth = null;
        Integer dateCompletedDay = null;
        if (medlineCitation.getDateCompleted() != null) {
            var dc = medlineCitation.getDateCompleted();
            if (dc.getYear() != null) {
                try {
                    dateCompletedYear = Integer.parseInt(dc.getYear().getValue());
                } catch (NumberFormatException e) {
                    log.warn("Invalid year: {}", dc.getYear().getValue());
                }
            }
            if (dc.getMonth() != null) {
                try {
                    dateCompletedMonth = Integer.parseInt(dc.getMonth().getValue());
                } catch (NumberFormatException e) {
                    log.warn("Invalid month: {}", dc.getMonth().getValue());
                }
            }
            if (dc.getDay() != null) {
                try {
                    dateCompletedDay = Integer.parseInt(dc.getDay().getValue());
                } catch (NumberFormatException e) {
                    log.warn("Invalid day: {}", dc.getDay().getValue());
                }
            }
            if (dateCompletedYear != null && dateCompletedMonth != null && dateCompletedDay != null) {
                try {
                    dateCompleted = java.time.LocalDate.of(dateCompletedYear, dateCompletedMonth, dateCompletedDay);
                } catch (Exception e) {
                    log.warn("Invalid DateCompleted: {}-{}-{}", dateCompletedYear, dateCompletedMonth, dateCompletedDay);
                }
            }
        }

        // DateRevised 추출 / Extract date revised
        java.time.LocalDate dateRevised = null;
        Integer dateRevisedYear = null;
        Integer dateRevisedMonth = null;
        Integer dateRevisedDay = null;
        if (medlineCitation.getDateRevised() != null) {
            var dr = medlineCitation.getDateRevised();
            if (dr.getYear() != null) {
                try {
                    dateRevisedYear = Integer.parseInt(dr.getYear().getValue());
                } catch (NumberFormatException e) {
                    log.warn("Invalid year: {}", dr.getYear().getValue());
                }
            }
            if (dr.getMonth() != null) {
                try {
                    dateRevisedMonth = Integer.parseInt(dr.getMonth().getValue());
                } catch (NumberFormatException e) {
                    log.warn("Invalid month: {}", dr.getMonth().getValue());
                }
            }
            if (dr.getDay() != null) {
                try {
                    dateRevisedDay = Integer.parseInt(dr.getDay().getValue());
                } catch (NumberFormatException e) {
                    log.warn("Invalid day: {}", dr.getDay().getValue());
                }
            }
            if (dateRevisedYear != null && dateRevisedMonth != null && dateRevisedDay != null) {
                try {
                    dateRevised = java.time.LocalDate.of(dateRevisedYear, dateRevisedMonth, dateRevisedDay);
                } catch (Exception e) {
                    log.warn("Invalid DateRevised: {}-{}-{}", dateRevisedYear, dateRevisedMonth, dateRevisedDay);
                }
            }
        }

        // Journal 정보 추출 / Extract journal information
        String journalIssn = null;
        String journalIssnType = null;
        String journalTitle = null;
        String journalIsoAbbreviation = null;
        String journalCitedMedium = null;
        String journalVolume = null;
        String journalIssue = null;
        java.time.LocalDate journalPubDate = null;
        Integer journalPubYear = null;
        Integer journalPubMonth = null;
        Integer journalPubDay = null;
        String journalPubSeason = null;
        String journalMedlineDate = null;

        if (article.getJournal() != null) {
            var journal = article.getJournal();

            if (journal.getIssn() != null) {
                journalIssn = journal.getIssn().getValue();
                if (journal.getIssn().getIssnType() != null) {
                    journalIssnType = journal.getIssn().getIssnType().name();
                }
            }

            if (journal.getTitle() != null) {
                journalTitle = journal.getTitle().getValue();
            }
            if (journal.getIsoAbbreviation() != null) {
                journalIsoAbbreviation = journal.getIsoAbbreviation().getValue();
            }

            if (journal.getJournalIssue() != null) {
                var issue = journal.getJournalIssue();
                if (issue.getCitedMedium() != null) {
                    journalCitedMedium = issue.getCitedMedium().name();
                }
                if (issue.getVolume() != null) {
                    journalVolume = issue.getVolume().getValue();
                }
                if (issue.getIssue() != null) {
                    journalIssue = issue.getIssue().getValue();
                }

                if (issue.getPubDate() != null) {
                    var pubDate = issue.getPubDate();
                    if (pubDate.getYear() != null) {
                        try {
                            journalPubYear = Integer.parseInt(pubDate.getYear().getValue());
                        } catch (NumberFormatException e) {
                            log.warn("Invalid year: {}", pubDate.getYear().getValue());
                        }
                    }
                    if (pubDate.getMonth() != null) {
                        try {
                            journalPubMonth = Integer.parseInt(pubDate.getMonth().getValue());
                        } catch (NumberFormatException e) {
                            log.warn("Invalid month: {}", pubDate.getMonth().getValue());
                        }
                    }
                    if (pubDate.getDay() != null) {
                        try {
                            journalPubDay = Integer.parseInt(pubDate.getDay().getValue());
                        } catch (NumberFormatException e) {
                            log.warn("Invalid day: {}", pubDate.getDay().getValue());
                        }
                    }
                    if (pubDate.getSeason() != null) {
                        journalPubSeason = pubDate.getSeason().getValue();
                    }
                    if (pubDate.getMedlineDate() != null) {
                        journalMedlineDate = pubDate.getMedlineDate().getValue();
                    }

                    if (journalPubYear != null && journalPubMonth != null && journalPubDay != null) {
                        try {
                            journalPubDate = java.time.LocalDate.of(journalPubYear, journalPubMonth, journalPubDay);
                        } catch (Exception e) {
                            log.warn("Invalid JournalPubDate: {}-{}-{}", journalPubYear, journalPubMonth, journalPubDay);
                        }
                    }
                }
            }
        }

        // MedlineJournalInfo 추출 / Extract medline journal info
        String country = null;
        String medlineTa = null;
        String nlmUniqueId = null;
        String issnLinking = null;
        if (medlineCitation.getMedlineJournalInfo() != null) {
            var mjInfo = medlineCitation.getMedlineJournalInfo();
            if (mjInfo.getCountry() != null) {
                country = mjInfo.getCountry().getValue();
            }
            if (mjInfo.getMedlineTA() != null) {
                medlineTa = mjInfo.getMedlineTA().getValue();
            }
            if (mjInfo.getNlmUniqueID() != null) {
                nlmUniqueId = mjInfo.getNlmUniqueID().getValue();
            }
            if (mjInfo.getIssnLinking() != null) {
                issnLinking = mjInfo.getIssnLinking().getValue();
            }
        }

        // Reference Count 추출 / Extract reference count
        Integer numberOfReferences = null;
        if (medlineCitation.getNumberOfReferences() != null) {
            numberOfReferences = medlineCitation.getNumberOfReferences().getValue();
        }

        // COI Statement 추출 / Extract COI statement
        String coiStatement = null;
        if (medlineCitation.getCoiStatement() != null) {
            coiStatement = medlineCitation.getCoiStatement().getValue();
        }

        // Authors 추출 / Extract authors
        List<PubmedAuthorDto> authors = parseAuthors(article);

        // MeSH Headings 추출 / Extract MeSH headings
        List<PubmedMeshHeadingDto> meshHeadings = parseMeshHeadings(medlineCitation);

        // Keywords 추출 / Extract keywords
        List<PubmedKeywordDto> keywords = parseKeywords(medlineCitation);

        // Grants 추출 / Extract grants
        List<PubmedGrantDto> grants = parseGrants(medlineCitation);

        // Chemicals 추출 / Extract chemicals
        List<PubmedChemicalDto> chemicals = parseChemicals(medlineCitation);

        // Publication Types 추출 / Extract publication types
        List<PubmedPublicationTypeDto> publicationTypes = parsePublicationTypes(medlineCitation);

        // Article IDs 추출 / Extract article IDs
        List<PubmedArticleIdDto> articleIds = pubmedData != null ? parseArticleIds(pubmedData) : new ArrayList<>();

        // References 추출 / Extract references
        List<PubmedReferenceDto> references = pubmedData != null ? parseReferences(pubmedData) : new ArrayList<>();

        // Abstract Sections 추출 / Extract abstract sections
        List<PubmedAbstractSectionDto> abstractSections = parseAbstractSections(medlineCitation);

        // Article Dates 추출 / Extract article dates
        List<PubmedArticleDateDto> articleDates = parseArticleDates(medlineCitation);

        // Languages 추출 / Extract languages
        List<PubmedArticleLanguageDto> languages = parseLanguages(medlineCitation);

        // ELocation IDs 추출 / Extract elocation IDs
        List<PubmedElocationIdDto> elocationIds = parseElocationIds(medlineCitation);

        return PubmedArticleDto.builder()
                .pmid(pmid)
                .pmidVersion(pmidVersion)
                .citationOwner(citationOwner)
                .citationStatus(citationStatus)
                .versionId(versionId)
                .versionDate(versionDate)
                .indexingMethod(indexingMethod)
                .pubModel(pubModel)
                .articleTitle(articleTitle)
                .vernacularTitle(vernacularTitle)
                .abstractText(abstractText)
                .abstractCopyright(abstractCopyright)
                .startPage(startPage)
                .endPage(endPage)
                .medlinePgn(medlinePgn)
                .primaryLanguage(primaryLanguage)
                .dateCompleted(dateCompleted)
                .dateCompletedYear(dateCompletedYear)
                .dateCompletedMonth(dateCompletedMonth)
                .dateCompletedDay(dateCompletedDay)
                .dateRevised(dateRevised)
                .dateRevisedYear(dateRevisedYear)
                .dateRevisedMonth(dateRevisedMonth)
                .dateRevisedDay(dateRevisedDay)
                .journalIssn(journalIssn)
                .journalIssnType(journalIssnType)
                .journalTitle(journalTitle)
                .journalIsoAbbreviation(journalIsoAbbreviation)
                .journalCitedMedium(journalCitedMedium)
                .journalVolume(journalVolume)
                .journalIssue(journalIssue)
                .journalPubDate(journalPubDate)
                .journalPubYear(journalPubYear)
                .journalPubMonth(journalPubMonth)
                .journalPubDay(journalPubDay)
                .journalPubSeason(journalPubSeason)
                .journalMedlineDate(journalMedlineDate)
                .country(country)
                .medlineTa(medlineTa)
                .nlmUniqueId(nlmUniqueId)
                .issnLinking(issnLinking)
                .numberOfReferences(numberOfReferences)
                .coiStatement(coiStatement)
                .authors(authors)
                .meshHeadings(meshHeadings)
                .keywords(keywords)
                .grants(grants)
                .chemicals(chemicals)
                .publicationTypes(publicationTypes)
                .articleIds(articleIds)
                .references(references)
                .abstractSections(abstractSections)
                .articleDates(articleDates)
                .languages(languages)
                .elocationIds(elocationIds)
                .build();
    }

    /**
     * MeSH Headings 파싱 / Parse MeSH headings
     *
     * @param medlineCitation MedlineCitation 객체
     * @return MeSH Heading DTO 리스트
     */
    private List<PubmedMeshHeadingDto> parseMeshHeadings(io.brillianttiger.bio.parser.pubmed.model.MedlineCitation medlineCitation) {
        List<PubmedMeshHeadingDto> meshHeadings = new ArrayList<>();

        if (medlineCitation == null || medlineCitation.getMeshHeadingList() == null ||
                medlineCitation.getMeshHeadingList().getMeshHeadings() == null) {
            return meshHeadings;
        }

        int meshOrder = 1;
        for (var meshHeading : medlineCitation.getMeshHeadingList().getMeshHeadings()) {
            try {
                if (meshHeading.getDescriptorName() == null) {
                    continue;
                }

                String descriptorName = meshHeading.getDescriptorName().getValue();
                String descriptorUI = meshHeading.getDescriptorName().getUi();
                Boolean majorTopicYN = "Y".equals(meshHeading.getDescriptorName().getMajorTopicYN());

                // Qualifiers 파싱
                List<PubmedMeshQualifierDto> qualifiers = new ArrayList<>();
                if (meshHeading.getQualifierNames() != null) {
                    int qualifierOrder = 1;
                    for (var qualifier : meshHeading.getQualifierNames()) {
                        if (qualifier != null && qualifier.getValue() != null) {
                            qualifiers.add(PubmedMeshQualifierDto.builder()
                                    .qualifierName(qualifier.getValue())
                                    .qualifierUI(qualifier.getUi())
                                    .majorTopicYN("Y".equals(qualifier.getMajorTopicYN()))
                                    .qualifierOrder(qualifierOrder++)
                                    .build());
                        }
                    }
                }

                meshHeadings.add(PubmedMeshHeadingDto.builder()
                        .descriptorName(descriptorName)
                        .descriptorUI(descriptorUI)
                        .majorTopicYN(majorTopicYN)
                        .meshOrder(meshOrder++)
                        .qualifiers(qualifiers)
                        .build());

            } catch (Exception e) {
                log.error("Failed to parse MeSH heading: {}", meshHeading, e);
            }
        }

        return meshHeadings;
    }

    /**
     * Keywords 파싱 / Parse keywords
     *
     * @param medlineCitation MedlineCitation 객체
     * @return Keyword DTO 리스트
     */
    private List<PubmedKeywordDto> parseKeywords(io.brillianttiger.bio.parser.pubmed.model.MedlineCitation medlineCitation) {
        List<PubmedKeywordDto> keywords = new ArrayList<>();

        if (medlineCitation == null || medlineCitation.getKeywordLists() == null) {
            return keywords;
        }

        int keywordOrder = 1;
        for (var keywordList : medlineCitation.getKeywordLists()) {
            if (keywordList == null || keywordList.getKeywords() == null) {
                continue;
            }

            for (var keyword : keywordList.getKeywords()) {
                try {
                    if (keyword != null && keyword.getValue() != null) {
                        keywords.add(PubmedKeywordDto.builder()
                                .keyword(keyword.getValue())
                                .majorTopicYN("Y".equals(keyword.getMajorTopicYN()))
                                .keywordOrder(keywordOrder++)
                                .build());
                    }
                } catch (Exception e) {
                    log.error("Failed to parse keyword: {}", keyword, e);
                }
            }
        }

        return keywords;
    }

    /**
     * Author 정보 파싱 / Parse author information
     *
     * KR: Article에서 저자 정보를 추출하여 DTO 리스트로 변환
     * EN: Extract author information from Article and convert to DTO list
     *
     * @param article Article 객체 / Article object
     * @return Author DTO 리스트 / List of author DTOs
     */
    private List<PubmedAuthorDto> parseAuthors(io.brillianttiger.bio.parser.pubmed.model.Article article) {
        List<PubmedAuthorDto> authors = new ArrayList<>();

        if (article == null || article.getAuthorList() == null || article.getAuthorList().getAuthors() == null) {
            return authors;
        }

        int authorOrder = 1;
        for (var sourceAuthor : article.getAuthorList().getAuthors()) {
            try {
                PubmedAuthorDto authorDto = convertAuthorToDto(sourceAuthor, authorOrder);
                if (authorDto != null) {
                    authors.add(authorDto);
                    authorOrder++;
                }
            } catch (Exception e) {
                log.error("Failed to convert author: {}", sourceAuthor, e);
            }
        }

        return authors;
    }

    /**
     * Author 객체를 DTO로 변환 / Convert Author object to DTO
     *
     * KR: pubmed-parser의 Author 객체를 DTO로 변환
     * EN: Convert pubmed-parser Author object to DTO
     *
     * @param sourceAuthor Parser의 Author 객체 / Parser Author object
     * @param authorOrder 저자 순서 / Author order
     * @return Author DTO
     */
    private PubmedAuthorDto convertAuthorToDto(io.brillianttiger.bio.parser.pubmed.model.Author sourceAuthor, int authorOrder) {
        if (sourceAuthor == null) {
            return null;
        }

        // Basic author information / 기본 저자 정보
        String lastName = sourceAuthor.getLastName() != null ? sourceAuthor.getLastName().getValue() : null;
        String foreName = sourceAuthor.getForeName() != null ? sourceAuthor.getForeName().getValue() : null;
        String initials = sourceAuthor.getInitials() != null ? sourceAuthor.getInitials().getValue() : null;
        String suffix = sourceAuthor.getSuffix() != null ? sourceAuthor.getSuffix().getValue() : null;
        String collectiveName = sourceAuthor.getCollectiveName() != null ? sourceAuthor.getCollectiveName().getValue() : null;

        Boolean validYn = sourceAuthor.getValidYN() != null ? "Y".equals(sourceAuthor.getValidYN()) : null;
        Boolean equalContrib = sourceAuthor.getEqualContrib() != null ? "Y".equals(sourceAuthor.getEqualContrib()) : null;

        // Affiliations / 소속 정보 (수정: getAffiliationInfos() 메서드 사용)
        List<PubmedAuthorAffiliationDto> affiliations = new ArrayList<>();
        if (sourceAuthor.getAffiliationInfos() != null) {
            int affiliationOrder = 1;
            for (var affiliationInfo : sourceAuthor.getAffiliationInfos()) {
                if (affiliationInfo != null && affiliationInfo.getAffiliation() != null
                        && affiliationInfo.getAffiliation().getValue() != null) {
                    affiliations.add(PubmedAuthorAffiliationDto.builder()
                            .affiliation(affiliationInfo.getAffiliation().getValue())
                            .affiliationOrder(affiliationOrder++)
                            .build());
                }
            }
        }

        // Identifiers / 식별자 (수정: getSource()는 String 반환)
        List<PubmedAuthorIdentifierDto> identifiers = new ArrayList<>();
        if (sourceAuthor.getIdentifiers() != null) {
            for (var identifier : sourceAuthor.getIdentifiers()) {
                if (identifier != null && identifier.getValue() != null) {
                    identifiers.add(PubmedAuthorIdentifierDto.builder()
                            .source(identifier.getSource())
                            .identifier(identifier.getValue())
                            .build());
                }
            }
        }

        return PubmedAuthorDto.builder()
                .lastName(lastName)
                .foreName(foreName)
                .initials(initials)
                .suffix(suffix)
                .collectiveName(collectiveName)
                .validYn(validYn)
                .equalContrib(equalContrib)
                .authorOrder(authorOrder)
                .affiliations(affiliations)
                .identifiers(identifiers)
                .build();
    }

    /**
     * Grant 정보 파싱 / Parse grant information
     */
    private List<PubmedGrantDto> parseGrants(MedlineCitation citation) {
        List<PubmedGrantDto> grants = new ArrayList<>();

        if (citation.getArticle().getGrantList() == null) {
            return grants;
        }

        int grantOrder = 1;
        for (var grant : citation.getArticle().getGrantList().getGrants()) {
            grants.add(PubmedGrantDto.builder()
                    .grantId(grant.getGrantID() != null ? grant.getGrantID().getValue() : null)
                    .acronym(grant.getAcronym() != null ? grant.getAcronym().getValue() : null)
                    .agency(grant.getAgency() != null ? grant.getAgency().getValue() : null)
                    .country(grant.getCountry() != null ? grant.getCountry().getValue() : null)
                    .grantOrder(grantOrder++)
                    .build());
        }

        return grants;
    }

    /**
     * Chemical 정보 파싱 / Parse chemical information
     */
    private List<PubmedChemicalDto> parseChemicals(MedlineCitation citation) {
        List<PubmedChemicalDto> chemicals = new ArrayList<>();

        if (citation.getChemicalList() == null) {
            return chemicals;
        }

        int chemicalOrder = 1;
        for (var chemical : citation.getChemicalList().getChemicals()) {
            chemicals.add(PubmedChemicalDto.builder()
                    .registryNumber(chemical.getRegistryNumber() != null ? chemical.getRegistryNumber().getValue() : null)
                    .nameOfSubstance(chemical.getNameOfSubstance() != null ? chemical.getNameOfSubstance().getValue() : null)
                    .substanceUI(chemical.getNameOfSubstance() != null ? chemical.getNameOfSubstance().getUi() : null)
                    .chemicalOrder(chemicalOrder++)
                    .build());
        }

        return chemicals;
    }

    /**
     * PublicationType 정보 파싱 / Parse publication type information
     */
    private List<PubmedPublicationTypeDto> parsePublicationTypes(MedlineCitation citation) {
        List<PubmedPublicationTypeDto> publicationTypes = new ArrayList<>();

        // 수정: getPublicationTypeList() 메서드 사용
        if (citation.getArticle() == null || citation.getArticle().getPublicationTypeList() == null
                || citation.getArticle().getPublicationTypeList().getPublicationTypes() == null) {
            return publicationTypes;
        }

        int typeOrder = 1;
        for (var pubType : citation.getArticle().getPublicationTypeList().getPublicationTypes()) {
            publicationTypes.add(PubmedPublicationTypeDto.builder()
                    .publicationType(pubType.getValue())
                    .publicationTypeUI(pubType.getUi())
                    .publicationTypeOrder(typeOrder++)
                    .build());
        }

        return publicationTypes;
    }

    /**
     * ArticleId 정보 파싱 / Parse article ID information
     */
    private List<PubmedArticleIdDto> parseArticleIds(PubmedData pubmedData) {
        List<PubmedArticleIdDto> articleIds = new ArrayList<>();

        if (pubmedData.getArticleIdList() == null) {
            return articleIds;
        }

        for (var articleId : pubmedData.getArticleIdList().getArticleIds()) {
            articleIds.add(PubmedArticleIdDto.builder()
                    .idType(articleId.getIdType() != null ? articleId.getIdType().getValue() : null)
                    .idValue(articleId.getValue())
                    .build());
        }

        return articleIds;
    }

    /**
     * Reference 정보 파싱 / Parse reference information
     */
    private List<PubmedReferenceDto> parseReferences(PubmedData pubmedData) {
        List<PubmedReferenceDto> references = new ArrayList<>();

        // 수정: getReferenceLists() 메서드 사용
        if (pubmedData.getReferenceLists() == null) {
            return references;
        }

        for (var refList : pubmedData.getReferenceLists()) {
            if (refList.getReferences() == null) {
                continue;
            }

            for (var reference : refList.getReferences()) {
                List<PubmedReferenceArticleIdDto> refArticleIds = new ArrayList<>();

                if (reference.getArticleIdList() != null && reference.getArticleIdList().getArticleIds() != null) {
                    for (var articleId : reference.getArticleIdList().getArticleIds()) {
                        String idType = articleId.getIdType() != null ? articleId.getIdType().getValue() : null;
                        refArticleIds.add(PubmedReferenceArticleIdDto.builder()
                                .idType(idType)
                                .idValue(articleId.getValue())
                                .build());
                    }
                }

                // Citation 객체에서 getValue() 호출
                String citationText = reference.getCitation() != null ?
                    reference.getCitation().getValue() : null;

                references.add(PubmedReferenceDto.builder()
                        .citation(citationText)
                        .articleIds(refArticleIds)
                        .build());
            }
        }

        return references;
    }

    /**
     * AbstractSection 정보 파싱 / Parse abstract section information
     */
    private List<PubmedAbstractSectionDto> parseAbstractSections(MedlineCitation citation) {
        List<PubmedAbstractSectionDto> sections = new ArrayList<>();

        // 수정: getAbstractInfo() 메서드 사용
        if (citation.getArticle() == null || citation.getArticle().getAbstractInfo() == null ||
            citation.getArticle().getAbstractInfo().getAbstractTexts() == null) {
            return sections;
        }

        int sectionOrder = 1;
        for (var abstractText : citation.getArticle().getAbstractInfo().getAbstractTexts()) {
            String nlmCategory = abstractText.getNlmCategory() != null ?
                abstractText.getNlmCategory().name() : null;

            sections.add(PubmedAbstractSectionDto.builder()
                    .label(abstractText.getLabel())
                    .nlmCategory(nlmCategory)
                    .abstractText(abstractText.getValue())
                    .sectionOrder(sectionOrder++)
                    .build());
        }

        return sections;
    }

    /**
     * ArticleDate 정보 파싱 / Parse article date information
     */
    private List<PubmedArticleDateDto> parseArticleDates(MedlineCitation citation) {
        List<PubmedArticleDateDto> articleDates = new ArrayList<>();

        // 수정: getArticleDates() 메서드 사용 (List 직접 반환)
        if (citation.getArticle() == null || citation.getArticle().getArticleDates() == null) {
            return articleDates;
        }

        for (var articleDate : citation.getArticle().getArticleDates()) {
            Integer year = null;
            Integer month = null;
            Integer day = null;

            if (articleDate.getYear() != null && articleDate.getYear().getValue() != null) {
                try {
                    year = Integer.parseInt(articleDate.getYear().getValue());
                } catch (NumberFormatException e) {
                    log.warn("Invalid year in ArticleDate: {}", articleDate.getYear().getValue());
                }
            }
            if (articleDate.getMonth() != null && articleDate.getMonth().getValue() != null) {
                try {
                    month = Integer.parseInt(articleDate.getMonth().getValue());
                } catch (NumberFormatException e) {
                    log.warn("Invalid month in ArticleDate: {}", articleDate.getMonth().getValue());
                }
            }
            if (articleDate.getDay() != null && articleDate.getDay().getValue() != null) {
                try {
                    day = Integer.parseInt(articleDate.getDay().getValue());
                } catch (NumberFormatException e) {
                    log.warn("Invalid day in ArticleDate: {}", articleDate.getDay().getValue());
                }
            }

            LocalDate date = null;
            if (year != null && month != null && day != null) {
                try {
                    date = LocalDate.of(year, month, day);
                } catch (Exception e) {
                    log.warn("Invalid date in ArticleDate: {}-{}-{}", year, month, day);
                }
            }

            articleDates.add(PubmedArticleDateDto.builder()
                    .dateType(articleDate.getDateType())
                    .date(date)
                    .year(year)
                    .month(month)
                    .day(day)
                    .build());
        }

        return articleDates;
    }

    /**
     * Language 정보 파싱 / Parse language information
     */
    private List<PubmedArticleLanguageDto> parseLanguages(MedlineCitation citation) {
        List<PubmedArticleLanguageDto> languages = new ArrayList<>();

        // 수정: getLanguages() 메서드 사용 (Language 객체 리스트 반환)
        if (citation.getArticle() == null || citation.getArticle().getLanguages() == null) {
            return languages;
        }

        int languageOrder = 1;
        for (var language : citation.getArticle().getLanguages()) {
            if (language != null && language.getValue() != null) {
                languages.add(PubmedArticleLanguageDto.builder()
                        .language(language.getValue())
                        .languageOrder(languageOrder++)
                        .build());
            }
        }

        return languages;
    }

    /**
     * ElocationId 정보 파싱 / Parse elocation ID information
     */
    private List<PubmedElocationIdDto> parseElocationIds(MedlineCitation citation) {
        List<PubmedElocationIdDto> elocationIds = new ArrayList<>();

        // 수정: getELocationIDs() 메서드 사용 (List 직접 반환)
        if (citation.getArticle() == null || citation.getArticle().getELocationIDs() == null) {
            return elocationIds;
        }

        for (var elocationId : citation.getArticle().getELocationIDs()) {
            if (elocationId != null) {
                String eIdType = elocationId.getEIdType() != null ?
                    elocationId.getEIdType().name() : null;

                elocationIds.add(PubmedElocationIdDto.builder()
                        .eIdType(eIdType)
                        .validYN(elocationId.getValidYN())
                        .eLocationId(elocationId.getValue())
                        .build());
            }
        }

        return elocationIds;
    }
}
