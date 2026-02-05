package io.brillianttiger.bio.datacollector.pubmed.api;

import java.util.List;

/**
 * PubMed 데이터 저장 서비스 인터페이스 / PubMed data storage service interface
 *
 * KR: 다른 모듈에서 PubMed 데이터를 저장하기 위한 공개 API
 * EN: Public API for storing PubMed data from other modules
 */
public interface PubmedStorageService {

    /**
     * PubMed 논문 데이터 저장 / Save PubMed article data
     *
     * @param articles 저장할 논문 목록 / List of articles to save
     */
    void saveArticles(List<PubmedArticleDto> articles);

    /**
     * 단일 PubMed 논문 데이터 저장 / Save single PubMed article data
     *
     * @param article 저장할 논문 / Article to save
     */
    void saveArticle(PubmedArticleDto article);
}
