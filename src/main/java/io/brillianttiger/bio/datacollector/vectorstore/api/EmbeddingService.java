package io.brillianttiger.bio.datacollector.vectorstore.api;

import java.util.List;

/**
 * 임베딩 서비스 인터페이스 / Embedding Service Interface
 *
 * KR: 텍스트를 벡터로 변환하는 임베딩 서비스
 * EN: Service for converting text to embedding vectors
 */
public interface EmbeddingService {

    /**
     * 단일 텍스트 임베딩 생성 / Generate embedding for single text
     *
     * @param text 임베딩할 텍스트 / Text to embed
     * @return 임베딩 벡터 / Embedding vector
     */
    float[] embed(String text);

    /**
     * 배치 텍스트 임베딩 생성 / Generate embeddings for batch texts
     *
     * KR: 여러 텍스트를 한 번에 임베딩 (성능 최적화)
     * EN: Embed multiple texts at once (performance optimization)
     *
     * @param texts 임베딩할 텍스트 목록 / List of texts to embed
     * @return 임베딩 벡터 목록 / List of embedding vectors
     */
    List<float[]> embedBatch(List<String> texts);

    /**
     * 임베딩 모델명 반환 / Return embedding model name
     *
     * @return 모델명 / Model name (e.g., "openai-3-small", "aws-titan-v1")
     */
    String getModelName();

    /**
     * 임베딩 차원 수 반환 / Return embedding dimensions
     *
     * @return 차원 수 / Number of dimensions (e.g., 1536)
     */
    int getDimensions();
}
