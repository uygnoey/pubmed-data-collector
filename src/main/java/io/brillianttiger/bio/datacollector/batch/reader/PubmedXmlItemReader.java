package io.brillianttiger.bio.datacollector.batch.reader;

import io.brillianttiger.bio.datacollector.pubmed.api.PubmedArticleDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedAuthorDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedAuthorAffiliationDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedAuthorIdentifierDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedMeshHeadingDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedMeshQualifierDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedKeywordDto;
import io.brillianttiger.bio.parser.pubmed.parser.PubmedXmlParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemReader;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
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
        if (fileIterator != null && fileIterator.hasNext()) {
            Path nextFile = fileIterator.next();
            log.info("Reading file: {}", nextFile);

            try {
                // pubmed-parser로 XML 파싱 / Parse XML with pubmed-parser
                List<PubmedArticleDto> dtos = parseXmlFile(nextFile);

                articleIterator = dtos.iterator();
                log.info("Parsed {} articles from {}", dtos.size(), nextFile);

                return articleIterator.hasNext() ? articleIterator.next() : null;

            } catch (Exception e) {
                log.error("Failed to parse file: {}", nextFile, e);
                throw e;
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
                String descriptorUI = meshHeading.getDescriptorName().getUI();
                Boolean majorTopicYN = "Y".equals(meshHeading.getDescriptorName().getMajorTopicYN());

                // Qualifiers 파싱
                List<PubmedMeshQualifierDto> qualifiers = new ArrayList<>();
                if (meshHeading.getQualifierNames() != null) {
                    int qualifierOrder = 1;
                    for (var qualifier : meshHeading.getQualifierNames()) {
                        if (qualifier != null && qualifier.getValue() != null) {
                            qualifiers.add(PubmedMeshQualifierDto.builder()
                                    .qualifierName(qualifier.getValue())
                                    .qualifierUI(qualifier.getUI())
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
        String firstName = sourceAuthor.getFirstName() != null ? sourceAuthor.getFirstName().getValue() : null;
        String middleName = sourceAuthor.getMiddleName() != null ? sourceAuthor.getMiddleName().getValue() : null;
        String initials = sourceAuthor.getInitials() != null ? sourceAuthor.getInitials().getValue() : null;
        String suffix = sourceAuthor.getSuffix() != null ? sourceAuthor.getSuffix().getValue() : null;
        String collectiveName = sourceAuthor.getCollectiveName() != null ? sourceAuthor.getCollectiveName().getValue() : null;

        Boolean validYn = sourceAuthor.getValidYN() != null ? "Y".equals(sourceAuthor.getValidYN()) : null;
        Boolean equalContrib = sourceAuthor.getEqualContrib() != null ? "Y".equals(sourceAuthor.getEqualContrib()) : null;

        // Affiliations / 소속 정보
        List<PubmedAuthorAffiliationDto> affiliations = new ArrayList<>();
        if (sourceAuthor.getAffiliationInfo() != null && sourceAuthor.getAffiliationInfo().getAffiliations() != null) {
            int affiliationOrder = 1;
            for (var affiliation : sourceAuthor.getAffiliationInfo().getAffiliations()) {
                if (affiliation != null && affiliation.getValue() != null) {
                    affiliations.add(PubmedAuthorAffiliationDto.builder()
                            .affiliation(affiliation.getValue())
                            .affiliationOrder(affiliationOrder++)
                            .build());
                }
            }
        }

        // Identifiers / 식별자
        List<PubmedAuthorIdentifierDto> identifiers = new ArrayList<>();
        if (sourceAuthor.getIdentifiers() != null) {
            for (var identifier : sourceAuthor.getIdentifiers()) {
                if (identifier != null && identifier.getValue() != null) {
                    String source = identifier.getSource() != null ? identifier.getSource().name() : null;
                    identifiers.add(PubmedAuthorIdentifierDto.builder()
                            .source(source)
                            .identifier(identifier.getValue())
                            .build());
                }
            }
        }

        return PubmedAuthorDto.builder()
                .lastName(lastName)
                .foreName(foreName)
                .firstName(firstName)
                .middleName(middleName)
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
}
