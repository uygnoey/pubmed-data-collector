package io.brillianttiger.bio.datacollector.api.controller;

import io.brillianttiger.bio.datacollector.api.dto.SearchRequest;
import io.brillianttiger.bio.datacollector.api.dto.SearchResponse;
import io.brillianttiger.bio.datacollector.vectorstore.api.VectorStoreService;
import io.brillianttiger.bio.datacollector.vectorstore.domain.PubmedArticleVector;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
@Tag(name = "Search API", description = "벡터 유사도 검색 API / Vector similarity search API")
public class SearchController {

    private final VectorStoreService vectorStoreService;

    @PostMapping("/similarity")
    @Operation(
            summary = "유사 논문 검색 / Search similar articles",
            description = "자연어 쿼리로 유사한 논문을 검색합니다 / Searches similar articles using natural language query"
    )
    public ResponseEntity<SearchResponse> searchSimilar(@RequestBody SearchRequest request) {
        log.info("POST /api/v1/search/similarity - query={}", request.getQuery());

        if (request.getQuery() == null || request.getQuery().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        long startTime = System.currentTimeMillis();

        List<PubmedArticleVector> vectors;
        if (request.getMeshTerm() != null && !request.getMeshTerm().isBlank()) {
            vectors = vectorStoreService.searchSimilarWithMeshFilter(
                    request.getQuery(), request.getMeshTerm(), request.getTopK());
        } else {
            vectors = vectorStoreService.searchSimilar(request.getQuery(), request.getTopK());
        }

        long searchTime = System.currentTimeMillis() - startTime;

        List<SearchResponse.SimilarArticle> articles = vectors.stream()
                .map(v -> SearchResponse.SimilarArticle.builder()
                        .pmid(v.getPmid())
                        .title(v.getTitle())
                        .abstractText(v.getAbstractText())
                        .meshTerms(v.getMeshTerms() != null ? Arrays.asList(v.getMeshTerms()) : List.of())
                        .pubYear(v.getPubYear())
                        .journalTitle(v.getJournalTitle())
                        .language(v.getLanguage())
                        .build())
                .collect(Collectors.toList());

        SearchResponse response = SearchResponse.builder()
                .query(request.getQuery())
                .meshFilter(request.getMeshTerm())
                .totalHits(articles.size())
                .articles(articles)
                .searchTimeMs(searchTime)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/similar/{pmid}")
    @Operation(
            summary = "PMID 기반 유사 논문 검색 / Find similar articles by PMID",
            description = "특정 논문과 유사한 논문을 검색합니다 / Finds articles similar to a specific article"
    )
    public ResponseEntity<SearchResponse> findSimilar(
            @PathVariable Long pmid,
            @RequestParam(defaultValue = "10") int topK
    ) {
        log.info("GET /api/v1/search/similar/{}", pmid);

        PubmedArticleVector sourceVector = vectorStoreService.findByPmid(pmid);
        String queryText = (sourceVector.getTitle() != null ? sourceVector.getTitle() : "") + " " +
                (sourceVector.getAbstractText() != null ? sourceVector.getAbstractText().substring(0, Math.min(500, sourceVector.getAbstractText().length())) : "");

        List<PubmedArticleVector> vectors = vectorStoreService.searchSimilar(queryText, topK + 1).stream()
                .filter(v -> !v.getPmid().equals(pmid))
                .limit(topK)
                .collect(Collectors.toList());

        List<SearchResponse.SimilarArticle> articles = vectors.stream()
                .map(v -> SearchResponse.SimilarArticle.builder()
                        .pmid(v.getPmid())
                        .title(v.getTitle())
                        .abstractText(v.getAbstractText())
                        .meshTerms(v.getMeshTerms() != null ? Arrays.asList(v.getMeshTerms()) : List.of())
                        .pubYear(v.getPubYear())
                        .journalTitle(v.getJournalTitle())
                        .language(v.getLanguage())
                        .build())
                .collect(Collectors.toList());

        SearchResponse response = SearchResponse.builder()
                .query("Similar to PMID " + pmid)
                .totalHits(articles.size())
                .articles(articles)
                .searchTimeMs(0L)
                .build();

        return ResponseEntity.ok(response);
    }
}
