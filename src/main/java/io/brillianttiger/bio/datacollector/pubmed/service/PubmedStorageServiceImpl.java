package io.brillianttiger.bio.datacollector.pubmed.service;

import io.brillianttiger.bio.datacollector.pubmed.api.PubmedArticleDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedStorageService;
import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticle;
import io.brillianttiger.bio.datacollector.pubmed.repository.PubmedArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Override
    @Transactional
    public void saveArticles(List<PubmedArticleDto> articles) {
        List<PubmedArticle> entities = articles.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());

        pubmedArticleRepository.saveAll(entities);
        log.info("Saved {} PubMed articles", entities.size());
    }

    @Override
    @Transactional
    public void saveArticle(PubmedArticleDto article) {
        PubmedArticle entity = toEntity(article);
        pubmedArticleRepository.save(entity);
        log.debug("Saved PubMed article: PMID={}", article.getPmid());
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
