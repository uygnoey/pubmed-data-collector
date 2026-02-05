package io.brillianttiger.bio.datacollector.api.controller;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticle;
import io.brillianttiger.bio.datacollector.pubmed.repository.PubmedArticleRepository;
import io.brillianttiger.bio.datacollector.vectorstore.domain.PubmedArticleVector;
import io.brillianttiger.bio.datacollector.vectorstore.repository.PubmedArticleVectorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 논문 조회 REST API Controller / Article Query REST API Controller
 *
 * KR: PubMed 논문 조회 API 엔드포인트
 * EN: PubMed article query API endpoints
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final PubmedArticleRepository articleRepository;
    private final PubmedArticleVectorRepository vectorRepository;

    /**
     * PMID로 논문 조회 / Get article by PMID
     *
     * @param pmid PubMed ID
     * @return 논문 정보 / Article information
     */
    @GetMapping("/{pmid}")
    public ResponseEntity<PubmedArticle> getArticle(@PathVariable Long pmid) {
        log.debug("Fetching article: PMID={}", pmid);
        return articleRepository.findById(pmid)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 논문 목록 조회 (페이징) / Get article list (paginated)
     *
     * @param page 페이지 번호 / Page number (0-based)
     * @param size 페이지 크기 / Page size
     * @return 논문 목록 / List of articles
     */
    @GetMapping
    public ResponseEntity<Page<PubmedArticle>> getArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.debug("Fetching articles: page={}, size={}", page, size);
        Page<PubmedArticle> articles = articleRepository.findAll(
                PageRequest.of(page, size, Sort.by("pmid").descending())
        );
        return ResponseEntity.ok(articles);
    }

    /**
     * 통계 정보 조회 / Get statistics
     *
     * @return 통계 정보 / Statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        long totalArticles = articleRepository.count();
        long totalVectors = vectorRepository.count();
        double vectorizationRate = totalArticles > 0 ?
                (double) totalVectors / totalArticles * 100 : 0;

        Map<String, Object> stats = Map.of(
                "totalArticles", totalArticles,
                "totalVectors", totalVectors,
                "vectorizationRate", String.format("%.2f%%", vectorizationRate),
                "pendingVectorization", Math.max(0, totalArticles - totalVectors)
        );

        return ResponseEntity.ok(stats);
    }

    /**
     * PMID 존재 여부 확인 / Check if PMID exists
     *
     * @param pmid PubMed ID
     * @return 존재 여부 / Existence
     */
    @GetMapping("/{pmid}/exists")
    public ResponseEntity<Map<String, Boolean>> checkExists(@PathVariable Long pmid) {
        boolean exists = articleRepository.existsById(pmid);
        boolean hasVector = vectorRepository.existsByPmid(pmid);

        return ResponseEntity.ok(Map.of(
                "exists", exists,
                "hasVector", hasVector
        ));
    }
}
