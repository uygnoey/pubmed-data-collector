package io.brillianttiger.bio.datacollector.pubmed.service;

import io.brillianttiger.bio.datacollector.pubmed.api.*;
import io.brillianttiger.bio.datacollector.pubmed.domain.*;
import io.brillianttiger.bio.datacollector.pubmed.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * PubMed 데이터 저장 서비스 구현체 / PubMed data storage service implementation
 *
 * KR: PubMed 논문 데이터를 데이터베이스에 저장하는 서비스
 * EN: Service for storing PubMed article data to database
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PubmedStorageServiceImpl implements PubmedStorageService {

    private final PubmedArticleRepository pubmedArticleRepository;
    private final PubmedAuthorRepository pubmedAuthorRepository;
    private final PubmedAuthorAffiliationRepository pubmedAuthorAffiliationRepository;
    private final PubmedAuthorIdentifierRepository pubmedAuthorIdentifierRepository;
    private final PubmedMeshHeadingRepository pubmedMeshHeadingRepository;
    private final PubmedMeshQualifierRepository pubmedMeshQualifierRepository;
    private final PubmedKeywordRepository pubmedKeywordRepository;
    private final PubmedGrantRepository pubmedGrantRepository;
    private final PubmedChemicalRepository pubmedChemicalRepository;
    private final PubmedPublicationTypeRepository pubmedPublicationTypeRepository;
    private final PubmedArticleIdRepository pubmedArticleIdRepository;
    private final PubmedReferenceRepository pubmedReferenceRepository;
    private final PubmedReferenceArticleIdRepository pubmedReferenceArticleIdRepository;
    private final PubmedAbstractSectionRepository pubmedAbstractSectionRepository;
    private final PubmedArticleDateRepository pubmedArticleDateRepository;
    private final PubmedArticleLanguageRepository pubmedArticleLanguageRepository;
    private final PubmedElocationIdRepository pubmedElocationIdRepository;

    @Override
    @Transactional
    public void saveArticles(List<PubmedArticleDto> articles) {
        log.info("Saving {} PubMed articles with all related entities", articles.size());

        for (PubmedArticleDto articleDto : articles) {
            try {
                saveArticle(articleDto);
            } catch (Exception e) {
                log.error("Failed to save article PMID={}", articleDto.getPmid(), e);
                // Continue with next article
            }
        }

        log.info("Completed saving {} articles", articles.size());
    }

    @Override
    @Transactional
    public void saveArticle(PubmedArticleDto articleDto) {
        if (articleDto == null || articleDto.getPmid() == null) {
            log.warn("Skipping null article or article without PMID");
            return;
        }

        Long pmid = articleDto.getPmid();
        log.debug("Saving article PMID={} with all related entities", pmid);

        // 1. Article 저장 / Save article
        PubmedArticle article = toEntity(articleDto);
        pubmedArticleRepository.save(article);
        log.debug("Saved article PMID={}", pmid);

        // 2. Authors 저장 / Save authors
        if (articleDto.getAuthors() != null && !articleDto.getAuthors().isEmpty()) {
            saveAuthors(pmid, articleDto.getAuthors());
        }

        // 3. MeSH Headings 저장 / Save MeSH headings
        if (articleDto.getMeshHeadings() != null && !articleDto.getMeshHeadings().isEmpty()) {
            saveMeshHeadings(pmid, articleDto.getMeshHeadings());
        }

        // 4. Keywords 저장 / Save keywords
        if (articleDto.getKeywords() != null && !articleDto.getKeywords().isEmpty()) {
            saveKeywords(pmid, articleDto.getKeywords());
        }

        // 5. Grants 저장 / Save grants
        if (articleDto.getGrants() != null && !articleDto.getGrants().isEmpty()) {
            saveGrants(pmid, articleDto.getGrants());
        }

        // 6. Chemicals 저장 / Save chemicals
        if (articleDto.getChemicals() != null && !articleDto.getChemicals().isEmpty()) {
            saveChemicals(pmid, articleDto.getChemicals());
        }

        // 7. Publication Types 저장 / Save publication types
        if (articleDto.getPublicationTypes() != null && !articleDto.getPublicationTypes().isEmpty()) {
            savePublicationTypes(pmid, articleDto.getPublicationTypes());
        }

        // 8. Article IDs 저장 / Save article IDs
        if (articleDto.getArticleIds() != null && !articleDto.getArticleIds().isEmpty()) {
            saveArticleIds(pmid, articleDto.getArticleIds());
        }

        // 9. References 저장 / Save references
        if (articleDto.getReferences() != null && !articleDto.getReferences().isEmpty()) {
            saveReferences(pmid, articleDto.getReferences());
        }

        // 10. Abstract Sections 저장 / Save abstract sections
        if (articleDto.getAbstractSections() != null && !articleDto.getAbstractSections().isEmpty()) {
            saveAbstractSections(pmid, articleDto.getAbstractSections());
        }

        // 11. Article Dates 저장 / Save article dates
        if (articleDto.getArticleDates() != null && !articleDto.getArticleDates().isEmpty()) {
            saveArticleDates(pmid, articleDto.getArticleDates());
        }

        // 12. Languages 저장 / Save languages
        if (articleDto.getLanguages() != null && !articleDto.getLanguages().isEmpty()) {
            saveLanguages(pmid, articleDto.getLanguages());
        }

        // 13. Elocation IDs 저장 / Save elocation IDs
        if (articleDto.getElocationIds() != null && !articleDto.getElocationIds().isEmpty()) {
            saveElocationIds(pmid, articleDto.getElocationIds());
        }

        log.debug("Completed saving article PMID={} with all related data", pmid);
    }

    /**
     * 저자 정보 저장 / Save author information
     *
     * @param pmid PubMed ID
     * @param authorDtos 저자 DTO 리스트 / List of author DTOs
     */
    private void saveAuthors(Long pmid, List<PubmedAuthorDto> authorDtos) {
        for (PubmedAuthorDto authorDto : authorDtos) {
            // 1. Author 먼저 저장하여 ID 획득 / Save author first to get generated ID
            PubmedAuthor author = PubmedAuthor.builder()
                    .pmid(pmid)
                    .lastName(authorDto.getLastName())
                    .foreName(authorDto.getForeName())
                    .firstName(authorDto.getFirstName())
                    .middleName(authorDto.getMiddleName())
                    .initials(authorDto.getInitials())
                    .suffix(authorDto.getSuffix())
                    .collectiveName(authorDto.getCollectiveName())
                    .validYn(authorDto.getValidYn())
                    .equalContrib(authorDto.getEqualContrib())
                    .authorOrder(authorDto.getAuthorOrder())
                    .build();

            PubmedAuthor savedAuthor = pubmedAuthorRepository.save(author);
            log.debug("Saved author ID={} for PMID={}", savedAuthor.getId(), pmid);

            // 2. Affiliations 저장 (authorId FK 사용) / Save affiliations with author ID
            if (authorDto.getAffiliations() != null && !authorDto.getAffiliations().isEmpty()) {
                List<PubmedAuthorAffiliation> affiliations = new ArrayList<>();
                for (PubmedAuthorAffiliationDto affDto : authorDto.getAffiliations()) {
                    affiliations.add(PubmedAuthorAffiliation.builder()
                            .authorId(savedAuthor.getId())
                            .affiliation(affDto.getAffiliation())
                            .affiliationOrder(affDto.getAffiliationOrder())
                            .build());
                }
                pubmedAuthorAffiliationRepository.saveAll(affiliations);
                log.debug("Saved {} affiliations for author ID={}", affiliations.size(), savedAuthor.getId());
            }

            // 3. Identifiers 저장 (authorId FK 사용) / Save identifiers with author ID
            if (authorDto.getIdentifiers() != null && !authorDto.getIdentifiers().isEmpty()) {
                List<PubmedAuthorIdentifier> identifiers = new ArrayList<>();
                for (PubmedAuthorIdentifierDto idDto : authorDto.getIdentifiers()) {
                    identifiers.add(PubmedAuthorIdentifier.builder()
                            .authorId(savedAuthor.getId())
                            .source(idDto.getSource())
                            .identifier(idDto.getIdentifier())
                            .build());
                }
                pubmedAuthorIdentifierRepository.saveAll(identifiers);
                log.debug("Saved {} identifiers for author ID={}", identifiers.size(), savedAuthor.getId());
            }
        }
    }

    /**
     * MeSH Headings 저장 / Save MeSH headings
     *
     * @param pmid PubMed ID
     * @param meshHeadingDtos MeSH Heading DTO 리스트
     */
    private void saveMeshHeadings(Long pmid, List<PubmedMeshHeadingDto> meshHeadingDtos) {
        for (PubmedMeshHeadingDto meshDto : meshHeadingDtos) {
            // 1. MeSH Heading 먼저 저장하여 ID 획득 / Save MeSH heading first to get generated ID
            PubmedMeshHeading meshHeading = PubmedMeshHeading.builder()
                    .pmid(pmid)
                    .descriptorName(meshDto.getDescriptorName())
                    .descriptorUi(meshDto.getDescriptorUI())
                    .descriptorMajorYn(meshDto.getMajorTopicYN())
                    .meshOrder(meshDto.getMeshOrder())
                    .build();

            PubmedMeshHeading savedMeshHeading = pubmedMeshHeadingRepository.save(meshHeading);
            log.debug("Saved MeSH heading ID={} for PMID={}", savedMeshHeading.getId(), pmid);

            // 2. Qualifiers 저장 (meshHeadingId FK 사용) / Save qualifiers with mesh heading ID
            if (meshDto.getQualifiers() != null && !meshDto.getQualifiers().isEmpty()) {
                List<PubmedMeshQualifier> qualifiers = new ArrayList<>();
                for (PubmedMeshQualifierDto qualifierDto : meshDto.getQualifiers()) {
                    qualifiers.add(PubmedMeshQualifier.builder()
                            .meshHeadingId(savedMeshHeading.getId())
                            .qualifierName(qualifierDto.getQualifierName())
                            .qualifierUi(qualifierDto.getQualifierUI())
                            .majorYn(qualifierDto.getMajorTopicYN())
                            .qualifierOrder(qualifierDto.getQualifierOrder())
                            .build());
                }
                pubmedMeshQualifierRepository.saveAll(qualifiers);
                log.debug("Saved {} qualifiers for MeSH heading ID={}", qualifiers.size(), savedMeshHeading.getId());
            }
        }
    }

    /**
     * Keywords 저장 / Save keywords
     *
     * @param pmid PubMed ID
     * @param keywordDtos Keyword DTO 리스트
     */
    private void saveKeywords(Long pmid, List<PubmedKeywordDto> keywordDtos) {
        List<PubmedKeyword> keywords = new ArrayList<>();

        for (PubmedKeywordDto keywordDto : keywordDtos) {
            keywords.add(PubmedKeyword.builder()
                    .pmid(pmid)
                    .keyword(keywordDto.getKeyword())
                    .majorTopicYn(keywordDto.getMajorTopicYN())
                    .keywordOrder(keywordDto.getKeywordOrder())
                    .build());
        }

        if (!keywords.isEmpty()) {
            pubmedKeywordRepository.saveAll(keywords);
            log.debug("Saved {} keywords for PMID={}", keywords.size(), pmid);
        }
    }

    /**
     * Grants 저장 / Save grants
     *
     * @param pmid PubMed ID
     * @param grantDtos Grant DTO 리스트
     */
    private void saveGrants(Long pmid, List<PubmedGrantDto> grantDtos) {
        List<PubmedGrant> grants = new ArrayList<>();

        for (PubmedGrantDto grantDto : grantDtos) {
            grants.add(PubmedGrant.builder()
                    .pmid(pmid)
                    .grantId(grantDto.getGrantId())
                    .acronym(grantDto.getAcronym())
                    .agency(grantDto.getAgency())
                    .country(grantDto.getCountry())
                    .grantOrder(grantDto.getGrantOrder())
                    .build());
        }

        if (!grants.isEmpty()) {
            pubmedGrantRepository.saveAll(grants);
            log.debug("Saved {} grants for PMID={}", grants.size(), pmid);
        }
    }

    /**
     * Chemicals 저장 / Save chemicals
     *
     * @param pmid PubMed ID
     * @param chemicalDtos Chemical DTO 리스트
     */
    private void saveChemicals(Long pmid, List<PubmedChemicalDto> chemicalDtos) {
        List<PubmedChemical> chemicals = new ArrayList<>();

        for (PubmedChemicalDto chemicalDto : chemicalDtos) {
            chemicals.add(PubmedChemical.builder()
                    .pmid(pmid)
                    .registryNumber(chemicalDto.getRegistryNumber())
                    .nameOfSubstance(chemicalDto.getNameOfSubstance())
                    .ui(chemicalDto.getSubstanceUI())
                    .chemicalOrder(chemicalDto.getChemicalOrder())
                    .build());
        }

        if (!chemicals.isEmpty()) {
            pubmedChemicalRepository.saveAll(chemicals);
            log.debug("Saved {} chemicals for PMID={}", chemicals.size(), pmid);
        }
    }

    /**
     * Publication Types 저장 / Save publication types
     *
     * @param pmid PubMed ID
     * @param publicationTypeDtos PublicationType DTO 리스트
     */
    private void savePublicationTypes(Long pmid, List<PubmedPublicationTypeDto> publicationTypeDtos) {
        List<PubmedPublicationType> publicationTypes = new ArrayList<>();

        for (PubmedPublicationTypeDto typeDto : publicationTypeDtos) {
            publicationTypes.add(PubmedPublicationType.builder()
                    .pmid(pmid)
                    .publicationType(typeDto.getPublicationType())
                    .ui(typeDto.getPublicationTypeUI())
                    .pubTypeOrder(typeDto.getPublicationTypeOrder())
                    .build());
        }

        if (!publicationTypes.isEmpty()) {
            pubmedPublicationTypeRepository.saveAll(publicationTypes);
            log.debug("Saved {} publication types for PMID={}", publicationTypes.size(), pmid);
        }
    }

    /**
     * Article IDs 저장 / Save article IDs
     *
     * @param pmid PubMed ID
     * @param articleIdDtos ArticleId DTO 리스트
     */
    private void saveArticleIds(Long pmid, List<PubmedArticleIdDto> articleIdDtos) {
        List<PubmedArticleId> articleIds = new ArrayList<>();

        for (PubmedArticleIdDto idDto : articleIdDtos) {
            articleIds.add(PubmedArticleId.builder()
                    .pmid(pmid)
                    .idType(idDto.getIdType())
                    .articleId(idDto.getIdValue())
                    .build());
        }

        if (!articleIds.isEmpty()) {
            pubmedArticleIdRepository.saveAll(articleIds);
            log.debug("Saved {} article IDs for PMID={}", articleIds.size(), pmid);
        }
    }

    /**
     * References 저장 / Save references
     *
     * @param pmid PubMed ID
     * @param referenceDtos Reference DTO 리스트
     */
    private void saveReferences(Long pmid, List<PubmedReferenceDto> referenceDtos) {
        int refOrder = 1;
        for (PubmedReferenceDto refDto : referenceDtos) {
            // 1. Reference 먼저 저장하여 ID 획득 / Save reference first to get generated ID
            PubmedReference reference = PubmedReference.builder()
                    .pmid(pmid)
                    .citation(refDto.getCitation())
                    .referenceOrder(refOrder)
                    .build();

            PubmedReference savedReference = pubmedReferenceRepository.save(reference);
            log.debug("Saved reference ID={} for PMID={}", savedReference.getId(), pmid);

            // 2. Reference Article IDs 저장 (referenceId FK 사용) / Save reference article IDs with reference ID
            if (refDto.getArticleIds() != null && !refDto.getArticleIds().isEmpty()) {
                List<PubmedReferenceArticleId> referenceArticleIds = new ArrayList<>();
                for (PubmedReferenceArticleIdDto refIdDto : refDto.getArticleIds()) {
                    referenceArticleIds.add(PubmedReferenceArticleId.builder()
                            .referenceId(savedReference.getId())
                            .pmid(pmid)
                            .referenceOrder(refOrder)
                            .idType(refIdDto.getIdType())
                            .articleId(refIdDto.getIdValue())
                            .build());
                }
                pubmedReferenceArticleIdRepository.saveAll(referenceArticleIds);
                log.debug("Saved {} article IDs for reference ID={}", referenceArticleIds.size(), savedReference.getId());
            }

            refOrder++;
        }
    }

    /**
     * Abstract Sections 저장 / Save abstract sections
     *
     * @param pmid PubMed ID
     * @param abstractSectionDtos AbstractSection DTO 리스트
     */
    private void saveAbstractSections(Long pmid, List<PubmedAbstractSectionDto> abstractSectionDtos) {
        List<PubmedAbstractSection> sections = new ArrayList<>();

        for (PubmedAbstractSectionDto sectionDto : abstractSectionDtos) {
            sections.add(PubmedAbstractSection.builder()
                    .pmid(pmid)
                    .label(sectionDto.getLabel())
                    .nlmCategory(sectionDto.getNlmCategory())
                    .sectionText(sectionDto.getAbstractText())
                    .sectionOrder(sectionDto.getSectionOrder())
                    .build());
        }

        if (!sections.isEmpty()) {
            pubmedAbstractSectionRepository.saveAll(sections);
            log.debug("Saved {} abstract sections for PMID={}", sections.size(), pmid);
        }
    }

    /**
     * Article Dates 저장 / Save article dates
     *
     * @param pmid PubMed ID
     * @param articleDateDtos ArticleDate DTO 리스트
     */
    private void saveArticleDates(Long pmid, List<PubmedArticleDateDto> articleDateDtos) {
        List<PubmedArticleDate> articleDates = new ArrayList<>();

        for (PubmedArticleDateDto dateDto : articleDateDtos) {
            articleDates.add(PubmedArticleDate.builder()
                    .pmid(pmid)
                    .dateType(dateDto.getDateType())
                    .pubYear(dateDto.getYear())
                    .pubMonth(dateDto.getMonth())
                    .pubDay(dateDto.getDay())
                    .build());
        }

        if (!articleDates.isEmpty()) {
            pubmedArticleDateRepository.saveAll(articleDates);
            log.debug("Saved {} article dates for PMID={}", articleDates.size(), pmid);
        }
    }

    /**
     * Languages 저장 / Save languages
     *
     * @param pmid PubMed ID
     * @param languageDtos Language DTO 리스트
     */
    private void saveLanguages(Long pmid, List<PubmedArticleLanguageDto> languageDtos) {
        List<PubmedArticleLanguage> languages = new ArrayList<>();

        for (PubmedArticleLanguageDto langDto : languageDtos) {
            languages.add(PubmedArticleLanguage.builder()
                    .pmid(pmid)
                    .language(langDto.getLanguage())
                    .languageOrder(langDto.getLanguageOrder())
                    .build());
        }

        if (!languages.isEmpty()) {
            pubmedArticleLanguageRepository.saveAll(languages);
            log.debug("Saved {} languages for PMID={}", languages.size(), pmid);
        }
    }

    /**
     * Elocation IDs 저장 / Save elocation IDs
     *
     * @param pmid PubMed ID
     * @param elocationIdDtos ElocationId DTO 리스트
     */
    private void saveElocationIds(Long pmid, List<PubmedElocationIdDto> elocationIdDtos) {
        List<PubmedElocationId> elocationIds = new ArrayList<>();

        for (PubmedElocationIdDto idDto : elocationIdDtos) {
            elocationIds.add(PubmedElocationId.builder()
                    .pmid(pmid)
                    .eidType(idDto.getEIdType())
                    .validYn("Y".equals(idDto.getValidYN()))
                    .elocationId(idDto.getELocationId())
                    .build());
        }

        if (!elocationIds.isEmpty()) {
            pubmedElocationIdRepository.saveAll(elocationIds);
            log.debug("Saved {} elocation IDs for PMID={}", elocationIds.size(), pmid);
        }
    }

    /**
     * DTO를 Entity로 변환 / Convert DTO to Entity
     *
     * KR: PubmedArticleDto를 PubmedArticle 엔티티로 변환
     * EN: Convert PubmedArticleDto to PubmedArticle entity
     *
     * @param dto DTO
     * @return Entity
     */
    private PubmedArticle toEntity(PubmedArticleDto dto) {
        return PubmedArticle.builder()
                // PMID
                .pmid(dto.getPmid())
                .pmidVersion(dto.getPmidVersion())
                // MedlineCitation attributes / MedlineCitation 속성
                .citationOwner(dto.getCitationOwner())
                .citationStatus(dto.getCitationStatus())
                .versionId(dto.getVersionId())
                .versionDate(dto.getVersionDate())
                .indexingMethod(dto.getIndexingMethod())
                // Article attributes / Article 속성
                .pubModel(dto.getPubModel())
                // Article Core Fields / Article 핵심 필드
                .articleTitle(dto.getArticleTitle())
                .vernacularTitle(dto.getVernacularTitle())
                // Abstract / 초록
                .abstractText(dto.getAbstractText())
                .abstractCopyright(dto.getAbstractCopyright())
                // Pagination / 페이지네이션
                .startPage(dto.getStartPage())
                .endPage(dto.getEndPage())
                .medlinePgn(dto.getMedlinePgn())
                // Language / 언어
                .primaryLanguage(dto.getPrimaryLanguage())
                // Dates from MedlineCitation / MedlineCitation 날짜 정보
                .dateCompleted(dto.getDateCompleted())
                .dateCompletedYear(dto.getDateCompletedYear())
                .dateCompletedMonth(dto.getDateCompletedMonth())
                .dateCompletedDay(dto.getDateCompletedDay())
                .dateRevised(dto.getDateRevised())
                .dateRevisedYear(dto.getDateRevisedYear())
                .dateRevisedMonth(dto.getDateRevisedMonth())
                .dateRevisedDay(dto.getDateRevisedDay())
                // Journal Information / 저널 정보
                .journalIssn(dto.getJournalIssn())
                .journalIssnType(dto.getJournalIssnType())
                .journalTitle(dto.getJournalTitle())
                .journalIsoAbbreviation(dto.getJournalIsoAbbreviation())
                .journalCitedMedium(dto.getJournalCitedMedium())
                // JournalIssue / 저널 이슈
                .journalVolume(dto.getJournalVolume())
                .journalIssue(dto.getJournalIssue())
                .journalPubDate(dto.getJournalPubDate())
                .journalPubYear(dto.getJournalPubYear())
                .journalPubMonth(dto.getJournalPubMonth())
                .journalPubDay(dto.getJournalPubDay())
                .journalPubSeason(dto.getJournalPubSeason())
                .journalMedlineDate(dto.getJournalMedlineDate())
                // MedlineJournalInfo / Medline 저널 정보
                .country(dto.getCountry())
                .medlineTa(dto.getMedlineTa())
                .nlmUniqueId(dto.getNlmUniqueId())
                .issnLinking(dto.getIssnLinking())
                // Reference Count / 참고문헌 수
                .numberOfReferences(dto.getNumberOfReferences())
                // COI Statement / 이해충돌 선언
                .coiStatement(dto.getCoiStatement())
                .build();
    }
}
