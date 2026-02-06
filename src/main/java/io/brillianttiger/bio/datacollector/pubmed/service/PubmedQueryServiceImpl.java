package io.brillianttiger.bio.datacollector.pubmed.service;

import io.brillianttiger.bio.datacollector.pubmed.api.PubmedQueryService;
import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticle;
import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedMeshHeading;
import io.brillianttiger.bio.datacollector.pubmed.repository.PubmedArticleRepository;
import io.brillianttiger.bio.datacollector.pubmed.repository.PubmedMeshHeadingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * PubMed 논문 조회 서비스 구현 / PubMed Article Query Service Implementation
 *
 * KR: PubMed 논문 데이터 조회 서비스 구현체
 * EN: Implementation of PubMed article query service
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PubmedQueryServiceImpl implements PubmedQueryService {

    private final PubmedArticleRepository articleRepository;
    private final PubmedMeshHeadingRepository meshHeadingRepository;

    @Override
    public Optional<PubmedArticle> findById(Long pmid) {
        log.debug("Finding article by PMID: {}", pmid);
        return articleRepository.findById(pmid);
    }

    @Override
    public Page<PubmedArticle> findAll(Pageable pageable) {
        log.debug("Finding all articles with pagination: page={}, size={}",
                pageable.getPageNumber(), pageable.getPageSize());
        return articleRepository.findAll(pageable);
    }

    @Override
    public boolean existsById(Long pmid) {
        log.debug("Checking if article exists: PMID={}", pmid);
        return articleRepository.existsById(pmid);
    }

    @Override
    public long count() {
        log.debug("Counting total articles");
        return articleRepository.count();
    }

    @Override
    public List<PubmedMeshHeading> findMeshHeadingsByPmid(Long pmid) {
        log.debug("Finding MeSH headings for PMID: {}", pmid);
        return meshHeadingRepository.findByPmid(pmid);
    }

    @Override
    public List<PubmedArticle> findAllArticles() {
        log.debug("Finding all articles for vectorization");
        return articleRepository.findAll();
    }

    @Override
    public PubmedArticle findByPmid(Long pmid) {
        log.debug("Finding article by PMID: {}", pmid);
        return articleRepository.findById(pmid).orElse(null);
    }

    @Override
    public Page<PubmedArticle> searchByKeyword(String keyword, Pageable pageable) {
        log.debug("Searching articles by keyword: {}", keyword);
        return articleRepository.searchByKeyword(keyword, pageable);
    }

    @Override
    public Page<PubmedArticle> findByMeshTerm(String meshTerm, Pageable pageable) {
        log.debug("Finding articles by MeSH term: {}", meshTerm);
        return articleRepository.findByMeshTerm(meshTerm, pageable);
    }

    // TODO: Implement when needed
    // @Override
    // public long countByCreatedAtAfter(LocalDateTime dateTime) {
    //     log.debug("Counting articles created after: {}", dateTime);
    //     return articleRepository.countByCreatedAtAfter(dateTime);
    // }
}
