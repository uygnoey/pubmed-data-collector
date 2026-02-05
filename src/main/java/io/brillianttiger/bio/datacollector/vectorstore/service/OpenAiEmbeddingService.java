package io.brillianttiger.bio.datacollector.vectorstore.service;

import io.brillianttiger.bio.datacollector.vectorstore.api.EmbeddingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * OpenAI 임베딩 서비스 / OpenAI Embedding Service
 *
 * KR: OpenAI text-embedding-3-small 모델을 사용한 임베딩 생성
 * EN: Embedding generation using OpenAI text-embedding-3-small model
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "vectorstore.embedding.provider", havingValue = "openai")
public class OpenAiEmbeddingService implements EmbeddingService {

    private final EmbeddingModel embeddingModel;

    private static final String MODEL_NAME = "openai-3-small";
    private static final int DIMENSIONS = 1536;

    @Override
    public float[] embed(String text) {
        log.debug("Generating OpenAI embedding for text: {}",
                text.substring(0, Math.min(100, text.length())));

        try {
            EmbeddingResponse response = embeddingModel.embedForResponse(List.of(text));

            if (response.getResults().isEmpty()) {
                throw new RuntimeException("No embedding returned from OpenAI");
            }

            return response.getResults().get(0).getOutput();

        } catch (Exception e) {
            log.error("Failed to generate OpenAI embedding", e);
            throw new RuntimeException("OpenAI embedding generation failed", e);
        }
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        log.info("Generating OpenAI embeddings for {} texts", texts.size());

        try {
            EmbeddingRequest request = new EmbeddingRequest(texts, null);
            EmbeddingResponse response = embeddingModel.call(request);

            return response.getResults().stream()
                    .map(embedding -> embedding.getOutput())
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Failed to generate OpenAI batch embeddings", e);
            throw new RuntimeException("OpenAI batch embedding generation failed", e);
        }
    }

    @Override
    public String getModelName() {
        return MODEL_NAME;
    }

    @Override
    public int getDimensions() {
        return DIMENSIONS;
    }
}
