package io.brillianttiger.bio.datacollector.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Mock Embedding Model 설정 / Mock Embedding Model Configuration
 *
 * KR: OpenAI API 키가 없을 때 사용할 Mock EmbeddingModel 제공
 * EN: Provides mock EmbeddingModel when OpenAI API key is not configured
 */
@Slf4j
@Configuration
public class MockEmbeddingModelConfig {

    @Bean
    @ConditionalOnMissingBean(EmbeddingModel.class)
    public EmbeddingModel mockEmbeddingModel() {
        log.warn("⚠️  Using Mock EmbeddingModel - Vectorization will be skipped");
        log.warn("    To enable real vectorization, configure OPENAI_API_KEY environment variable");

        return new EmbeddingModel() {
            @Override
            public EmbeddingResponse call(EmbeddingRequest request) {
                log.debug("Mock embedding called - returning empty vectors");
                // Return empty embedding response
                return new EmbeddingResponse(new ArrayList<>());
            }

            @Override
            public float[] embed(Document document) {
                log.debug("Mock embed(Document) called - returning zero vector");
                // Return zero vector of dimension 1536 (OpenAI text-embedding-3-small dimension)
                return new float[1536];
            }

            @Override
            public List<float[]> embed(List<String> texts) {
                log.debug("Mock embed(List<String>) called - returning zero vectors");
                // Return zero vectors
                List<float[]> results = new ArrayList<>();
                for (String text : texts) {
                    results.add(new float[1536]);
                }
                return results;
            }

            @Override
            public float[] embed(String text) {
                log.debug("Mock embed(String) called - returning zero vector");
                // Return zero vector
                return new float[1536];
            }

            @Override
            public int dimensions() {
                return 1536; // OpenAI text-embedding-3-small dimension
            }
        };
    }
}
