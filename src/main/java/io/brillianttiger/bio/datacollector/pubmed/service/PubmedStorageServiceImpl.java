package io.brillianttiger.bio.datacollector.pubmed.service;

import io.brillianttiger.bio.datacollector.pubmed.api.PubmedArticleDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedAuthorAffiliationDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedAuthorDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedAuthorIdentifierDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedStorageService;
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
    // TODO: 나머지 Repository들도 주입 필요 (MeSH, Keyword, Grant 등)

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

        // TODO: 3. MeSH Headings 저장 / Save MeSH headings
        // TODO: 4. Keywords 저장 / Save keywords
        // TODO: 5. Grants 저장 / Save grants
        // TODO: 6. Chemicals 저장 / Save chemicals
        // TODO: 7. Other related entities 저장

        log.debug("Completed saving article PMID={} with all related data", pmid);
    }

    /**
     * 저자 정보 저장 / Save author information
     *
     * @param pmid PubMed ID
     * @param authorDtos 저자 DTO 리스트 / List of author DTOs
     */
    private void saveAuthors(Long pmid, List<PubmedAuthorDto> authorDtos) {
        List<PubmedAuthor> authors = new ArrayList<>();
        List<PubmedAuthorAffiliation> allAffiliations = new ArrayList<>();
        List<PubmedAuthorIdentifier> allIdentifiers = new ArrayList<>();

        for (PubmedAuthorDto authorDto : authorDtos) {
            // Author 엔티티 생성 / Create author entity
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
            authors.add(author);

            // Affiliations 추가 / Add affiliations
            if (authorDto.getAffiliations() != null) {
                for (PubmedAuthorAffiliationDto affDto : authorDto.getAffiliations()) {
                    allAffiliations.add(PubmedAuthorAffiliation.builder()
                            .pmid(pmid)
                            .authorOrder(authorDto.getAuthorOrder())
                            .affiliation(affDto.getAffiliation())
                            .affiliationOrder(affDto.getAffiliationOrder())
                            .build());
                }
            }

            // Identifiers 추가 / Add identifiers
            if (authorDto.getIdentifiers() != null) {
                for (PubmedAuthorIdentifierDto idDto : authorDto.getIdentifiers()) {
                    allIdentifiers.add(PubmedAuthorIdentifier.builder()
                            .pmid(pmid)
                            .authorOrder(authorDto.getAuthorOrder())
                            .source(idDto.getSource())
                            .identifier(idDto.getIdentifier())
                            .build());
                }
            }
        }

        // Batch 저장 / Batch save
        if (!authors.isEmpty()) {
            pubmedAuthorRepository.saveAll(authors);
            log.debug("Saved {} authors for PMID={}", authors.size(), pmid);
        }
        if (!allAffiliations.isEmpty()) {
            pubmedAuthorAffiliationRepository.saveAll(allAffiliations);
            log.debug("Saved {} author affiliations for PMID={}", allAffiliations.size(), pmid);
        }
        if (!allIdentifiers.isEmpty()) {
            pubmedAuthorIdentifierRepository.saveAll(allIdentifiers);
            log.debug("Saved {} author identifiers for PMID={}", allIdentifiers.size(), pmid);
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
