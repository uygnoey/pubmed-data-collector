package io.brillianttiger.bio.datacollector.vectorstore.service;

import io.brillianttiger.bio.datacollector.vectorstore.api.EmbeddingService;
import io.brillianttiger.bio.datacollector.vectorstore.api.VectorStoreService;
import io.brillianttiger.bio.datacollector.vectorstore.domain.PubmedArticleVector;
import io.brillianttiger.bio.datacollector.vectorstore.repository.PubmedArticleVectorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * 벡터 저장소 서비스 구현 / Vector Store Service Implementation
 *
 * KR: 논문 벡터 저장 및 검색 서비스 구현
 * EN: Implementation of vector storage and search service
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VectorStoreServiceImpl implements VectorStoreService {

    private final PubmedArticleVectorRepository vectorRepository;
    private final EmbeddingService embeddingService;

    @Override
    @Transactional
    public PubmedArticleVector save(PubmedArticleVector vector) {
        log.debug("Saving article vector for PMID: {}", vector.getPmid());
        return vectorRepository.save(vector);
    }

    @Override
    @Transactional
    public List<PubmedArticleVector> saveAll(List<PubmedArticleVector> vectors) {
        log.info("Batch saving {} article vectors", vectors.size());
        return vectorRepository.saveAll(vectors);
    }

    @Override
    public List<PubmedArticleVector> searchSimilarWithMeshFilter(String queryText, String meshTerm, int topK) {
        log.info("Searching similar articles with MeSH filter: {} (topK={})", meshTerm, topK);

        // Generate query embedding
        float[] queryEmbedding = embeddingService.embed(queryText);
        String embeddingString = floatArrayToString(queryEmbedding);

        // Search with MeSH filter
        return vectorRepository.findSimilarByMeshTerm(embeddingString, meshTerm, topK);
    }

    @Override
    public List<PubmedArticleVector> searchSimilar(String queryText, int topK) {
        log.info("Searching similar articles (topK={})", topK);

        // Generate query embedding
        float[] queryEmbedding = embeddingService.embed(queryText);
        String embeddingString = floatArrayToString(queryEmbedding);

        // Search without filter
        return vectorRepository.findSimilar(embeddingString, topK);
    }

    @Override
    public PubmedArticleVector findByPmid(Long pmid) {
        return vectorRepository.findByPmid(pmid)
                .orElseThrow(() -> new RuntimeException("Vector not found for PMID: " + pmid));
    }

    @Override
    public boolean existsByPmid(Long pmid) {
        return vectorRepository.existsByPmid(pmid);
    }

    /**
     * float 배열을 PostgreSQL vector 형식 문자열로 변환 / Convert float array to PostgreSQL vector string
     *
     * @param embedding 임베딩 벡터 / Embedding vector
     * @return PostgreSQL vector 문자열 / PostgreSQL vector string (e.g., "[0.1, 0.2, 0.3]")
     */
    private String floatArrayToString(float[] embedding) {
        return Arrays.toString(embedding);
    }
}
