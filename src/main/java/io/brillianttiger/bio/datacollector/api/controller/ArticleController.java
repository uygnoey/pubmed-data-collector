package io.brillianttiger.bio.datacollector.api.controller;

import io.brillianttiger.bio.datacollector.api.dto.ArticleResponse;
import io.brillianttiger.bio.datacollector.api.dto.StatsResponse;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedQueryService;
import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticle;
import io.brillianttiger.bio.datacollector.vectorstore.api.EmbeddingService;
import io.brillianttiger.bio.datacollector.vectorstore.api.VectorQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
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
@Tag(name = "Article API", description = "PubMed 논문 조회 및 통계 API / PubMed article query and statistics API")
public class ArticleController {

    private final PubmedQueryService pubmedQueryService;
    private final VectorQueryService vectorQueryService;
    private final EmbeddingService embeddingService;

    /**
     * PMID로 논문 조회 / Get article by PMID
     *
     * @param pmid PubMed ID
     * @return 논문 정보 / Article information
     */
    @GetMapping("/{pmid}")
    @Operation(
            summary = "논문 상세 조회 / Get article details",
            description = "PMID로 PubMed 논문 상세 정보를 조회합니다 / Retrieves PubMed article details by PMID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "조회 성공 / Success",
                    content = @Content(schema = @Schema(implementation = ArticleResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "논문을 찾을 수 없음 / Article not found"
            )
    })
    public ResponseEntity<ArticleResponse> getArticle(
            @Parameter(description = "PubMed ID", example = "38000001")
            @PathVariable Long pmid
    ) {
        log.info("GET /api/v1/articles/{} - Retrieving article", pmid);

        PubmedArticle article = pubmedQueryService.findByPmid(pmid);

        if (article == null) {
            log.warn("Article not found: PMID {}", pmid);
            return ResponseEntity.notFound().build();
        }

        ArticleResponse response = ArticleResponse.from(article);
        return ResponseEntity.ok(response);
    }

    /**
     * 논문 목록 조회 (페이징) / Get article list (paginated)
     *
     * @param page 페이지 번호 / Page number (0-based)
     * @param size 페이지 크기 / Page size
     * @param sort 정렬 기준 / Sort criteria
     * @return 논문 목록 / List of articles
     */
    @GetMapping
    @Operation(
            summary = "논문 목록 조회 / Get article list",
            description = "페이징된 PubMed 논문 목록을 조회합니다 / Retrieves paginated PubMed article list"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "조회 성공 / Success")
    })
    public ResponseEntity<Page<ArticleResponse>> getArticles(
            @Parameter(description = "페이지 번호 / Page number", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "페이지 크기 / Page size", example = "20")
            @RequestParam(defaultValue = "20") int size,

            @Parameter(description = "정렬 기준 / Sort by", example = "pmid,desc")
            @RequestParam(defaultValue = "pmid,desc") String sort
    ) {
        log.info("GET /api/v1/articles - page={}, size={}, sort={}", page, size, sort);

        // Parse sort parameter
        String[] sortParams = sort.split(",");
        String sortField = sortParams[0];
        Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        Page<PubmedArticle> articles = pubmedQueryService.findAll(pageable);
        Page<ArticleResponse> responses = articles.map(ArticleResponse::from);

        return ResponseEntity.ok(responses);
    }

    /**
     * 통계 정보 조회 / Get statistics
     *
     * @return 통계 정보 / Statistics
     */
    @GetMapping("/stats")
    @Operation(
            summary = "통계 정보 조회 / Get statistics",
            description = "시스템 전체 통계 정보를 조회합니다 / Retrieves system-wide statistics"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "조회 성공 / Success",
                    content = @Content(schema = @Schema(implementation = StatsResponse.class))
            )
    })
    public ResponseEntity<StatsResponse> getStats() {
        log.info("GET /api/v1/articles/stats - Retrieving statistics");

        long totalArticles = pubmedQueryService.count();
        long totalVectors = vectorQueryService.count();

        String vectorizationRate = StatsResponse.calculateVectorizationRate(totalArticles, totalVectors);
        long pendingVectorization = StatsResponse.calculatePendingVectorization(totalArticles, totalVectors);

        // 최근 24시간 이내 추가된 논문 수 조회
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        long recentArticles = pubmedQueryService.countByCreatedAtAfter(yesterday);

        StatsResponse response = StatsResponse.builder()
                .totalArticles(totalArticles)
                .totalVectors(totalVectors)
                .vectorizationRate(vectorizationRate)
                .pendingVectorization(pendingVectorization)
                .recentArticles(recentArticles)
                .embeddingModel(embeddingService.getModelName())
                .embeddingDimensions(embeddingService.getDimensions())
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * PMID 존재 여부 확인 / Check if PMID exists
     *
     * @param pmid PubMed ID
     * @return 존재 여부 / Existence
     */
    @GetMapping("/{pmid}/exists")
    @Operation(
            summary = "PMID 존재 여부 확인 / Check if PMID exists",
            description = "PMID 존재 및 벡터화 여부를 확인합니다 / Checks if PMID exists and is vectorized"
    )
    public ResponseEntity<Map<String, Boolean>> checkExists(
            @Parameter(description = "PubMed ID", example = "38000001")
            @PathVariable Long pmid
    ) {
        boolean exists = pubmedQueryService.existsById(pmid);
        boolean hasVector = vectorQueryService.existsByPmid(pmid);

        return ResponseEntity.ok(Map.of(
                "exists", exists,
                "hasVector", hasVector
        ));
    }

    /**
     * 논문 검색 (제목/초록) / Search articles (title/abstract)
     *
     * @param keyword 검색 키워드 / Search keyword
     * @param page 페이지 번호 / Page number
     * @param size 페이지 크기 / Page size
     * @return 검색 결과 / Search results
     */
    @GetMapping("/search")
    @Operation(
            summary = "논문 검색 / Search articles",
            description = "제목 또는 초록에서 키워드를 검색합니다 / Searches keyword in title or abstract"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "검색 성공 / Success")
    })
    public ResponseEntity<Page<ArticleResponse>> searchArticles(
            @Parameter(description = "검색 키워드 / Search keyword", example = "CRISPR")
            @RequestParam String keyword,

            @Parameter(description = "페이지 번호 / Page number", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "페이지 크기 / Page size", example = "20")
            @RequestParam(defaultValue = "20") int size
    ) {
        log.info("GET /api/v1/articles/search - keyword={}, page={}, size={}", keyword, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<PubmedArticle> articles = pubmedQueryService.searchByKeyword(keyword, pageable);
        Page<ArticleResponse> responses = articles.map(ArticleResponse::from);

        return ResponseEntity.ok(responses);
    }

    /**
     * MeSH Term으로 논문 조회 / Get articles by MeSH term
     *
     * @param meshTerm MeSH 용어 / MeSH term
     * @param page 페이지 번호 / Page number
     * @param size 페이지 크기 / Page size
     * @return 논문 목록 / Article list
     */
    @GetMapping("/mesh/{meshTerm}")
    @Operation(
            summary = "MeSH Term으로 논문 조회 / Get articles by MeSH term",
            description = "특정 MeSH Term이 포함된 논문을 조회합니다 / Retrieves articles containing specific MeSH term"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "조회 성공 / Success")
    })
    public ResponseEntity<Page<ArticleResponse>> getArticlesByMeshTerm(
            @Parameter(description = "MeSH 용어 / MeSH term", example = "CRISPR-Cas Systems")
            @PathVariable String meshTerm,

            @Parameter(description = "페이지 번호 / Page number", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "페이지 크기 / Page size", example = "20")
            @RequestParam(defaultValue = "20") int size
    ) {
        log.info("GET /api/v1/articles/mesh/{} - page={}, size={}", meshTerm, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<PubmedArticle> articles = pubmedQueryService.findByMeshTerm(meshTerm, pageable);
        Page<ArticleResponse> responses = articles.map(ArticleResponse::from);

        return ResponseEntity.ok(responses);
    }
}
