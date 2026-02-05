package io.brillianttiger.bio.datacollector.batch.processor;

import io.brillianttiger.bio.datacollector.pubmed.api.PubmedArticleDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

/**
 * PubMed Article Processor
 *
 * KR: PubMed Article 데이터를 검증하고 변환하는 Processor
 * EN: Processor that validates and transforms PubMed article data
 */
@Slf4j
@Component
public class PubmedProcessor implements ItemProcessor<PubmedArticleDto, PubmedArticleDto> {

    @Override
    public PubmedArticleDto process(PubmedArticleDto item) throws Exception {
        // 필수 필드 검증 / Validate required fields
        if (item.getPmid() == null) {
            log.warn("Skipping article without PMID");
            return null;
        }

        if (item.getArticleTitle() == null || item.getArticleTitle().isBlank()) {
            log.warn("Skipping article {} without title", item.getPmid());
            return null;
        }

        // 데이터 정규화 / Normalize data
        normalizeData(item);

        log.debug("Processed article: PMID={}", item.getPmid());
        return item;
    }

    /**
     * 데이터 정규화 / Normalize data
     *
     * KR: Article 데이터를 정규화하고 기본값 설정
     * EN: Normalize article data and set default values
     *
     * @param article PubMed Article DTO
     */
    private void normalizeData(PubmedArticleDto article) {
        // Title trim
        if (article.getArticleTitle() != null) {
            article.setArticleTitle(article.getArticleTitle().trim());
        }

        // Abstract trim
        if (article.getAbstractText() != null) {
            article.setAbstractText(article.getAbstractText().trim());
        }

        // TODO: 추가 정규화 로직 구현 / Implement additional normalization logic
    }
}
