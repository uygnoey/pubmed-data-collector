package io.brillianttiger.bio.datacollector.api.controller;

import io.brillianttiger.bio.datacollector.api.dto.VectorSearchRequest;
import io.brillianttiger.bio.datacollector.api.dto.VectorSearchResponse;
import io.brillianttiger.bio.datacollector.vectorstore.api.VectorStoreService;
import io.brillianttiger.bio.datacollector.vectorstore.domain.PubmedArticleVector;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 벡터 검색 REST API Controller / Vector Search REST API Controller
 *
 * KR: 유사 논문 검색 API 엔드포인트
 * EN: Similar article search API endpoints
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class VectorSearchController {

    private final VectorStoreService vectorStoreService;

    /**
     * 유사 논문 검색 / Search similar articles
     *
     * KR: 쿼리 텍스트와 유사한 논문을 검색
     * EN: Search articles similar to query text
     *
     * @param request 검색 요청 / Search request
     * @return 검색 결과 / Search results
     */
    @PostMapping("/similarity")
    public ResponseEntity<VectorSearchResponse> searchSimilar(@RequestBody VectorSearchRequest request) {
        log.info("Similarity search request: query='{}', meshTerm='{}', topK={}",
                request.getQuery(), request.getMeshTerm(), request.getTopK());

        long startTime = System.currentTimeMillis();

        // Validate request
        if (request.getQuery() == null || request.getQuery().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        // Search with MeSH filter if provided
        List<PubmedArticleVector> results;
        if (request.getMeshTerm() != null && !request.getMeshTerm().isBlank()) {
            results = vectorStoreService.searchSimilarWithMeshFilter(
                    request.getQuery(),
                    request.getMeshTerm(),
                    request.getTopK()
            );
        } else {
            results = vectorStoreService.searchSimilar(
                    request.getQuery(),
                    request.getTopK()
            );
        }

        // Convert to response
        List<VectorSearchResponse.ArticleSearchResult> articles = results.stream()
                .map(this::toSearchResult)
                .collect(Collectors.toList());

        long searchTime = System.currentTimeMillis() - startTime;

        VectorSearchResponse response = VectorSearchResponse.builder()
                .query(request.getQuery())
                .meshFilter(request.getMeshTerm())
                .totalHits(articles.size())
                .articles(articles)
                .searchTimeMs(searchTime)
                .build();

        log.info("Search completed: {} results in {}ms", articles.size(), searchTime);
        return ResponseEntity.ok(response);
    }

    /**
     * PMID로 유사 논문 검색 / Find similar articles by PMID
     *
     * KR: 특정 논문과 유사한 논문을 검색
     * EN: Find articles similar to a specific article
     *
     * @param pmid PubMed ID
     * @param topK 결과 개수 / Number of results
     * @return 검색 결과 / Search results
     */
    @GetMapping("/similar/{pmid}")
    public ResponseEntity<VectorSearchResponse> findSimilarByPmid(
            @PathVariable Long pmid,
            @RequestParam(defaultValue = "10") Integer topK) {

        log.info("Finding similar articles for PMID: {}, topK={}", pmid, topK);

        try {
            PubmedArticleVector sourceArticle = vectorStoreService.findByPmid(pmid);

            // Use source article's text for similarity search
            String queryText = sourceArticle.generateEmbeddingText();
            List<PubmedArticleVector> results = vectorStoreService.searchSimilar(queryText, topK + 1);

            // Exclude source article from results
            List<VectorSearchResponse.ArticleSearchResult> articles = results.stream()
                    .filter(article -> !article.getPmid().equals(pmid))
                    .limit(topK)
                    .map(this::toSearchResult)
                    .collect(Collectors.toList());

            VectorSearchResponse response = VectorSearchResponse.builder()
                    .query("Similar to PMID: " + pmid)
                    .totalHits(articles.size())
                    .articles(articles)
                    .build();

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to find similar articles for PMID: {}", pmid, e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * MeSH Term 기반 논문 필터링 / Filter articles by MeSH term
     *
     * KR: 특정 MeSH Term을 포함하는 논문 목록 조회
     * EN: Get articles containing specific MeSH term
     *
     * @param meshTerm MeSH 용어 / MeSH term
     * @param limit 결과 개수 제한 / Result limit
     * @return 논문 목록 / List of articles
     */
    @GetMapping("/mesh/{meshTerm}")
    public ResponseEntity<List<VectorSearchResponse.ArticleSearchResult>> findByMeshTerm(
            @PathVariable String meshTerm,
            @RequestParam(defaultValue = "50") Integer limit) {

        log.info("Filtering articles by MeSH term: {}, limit={}", meshTerm, limit);

        // TODO: Implement mesh term filtering in VectorStoreService
        // For now, use similarity search with mesh filter
        String query = "Articles about " + meshTerm;
        List<PubmedArticleVector> results = vectorStoreService.searchSimilarWithMeshFilter(
                query, meshTerm, limit);

        List<VectorSearchResponse.ArticleSearchResult> articles = results.stream()
                .map(this::toSearchResult)
                .collect(Collectors.toList());

        return ResponseEntity.ok(articles);
    }

    /**
     * 벡터 엔티티를 검색 결과 DTO로 변환 / Convert vector entity to search result DTO
     *
     * @param vector 벡터 엔티티 / Vector entity
     * @return 검색 결과 DTO / Search result DTO
     */
    private VectorSearchResponse.ArticleSearchResult toSearchResult(PubmedArticleVector vector) {
        return VectorSearchResponse.ArticleSearchResult.builder()
                .pmid(vector.getPmid())
                .title(vector.getTitle())
                .abstractText(vector.getAbstractText())
                .meshTerms(vector.getMeshTerms() != null ? Arrays.asList(vector.getMeshTerms()) : List.of())
                .pubYear(vector.getPubYear())
                .journalTitle(vector.getJournalTitle())
                .language(vector.getLanguage())
                .similarityScore(null)  // TODO: Calculate similarity score from distance
                .build();
    }
}
