package io.brillianttiger.bio.datacollector.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 통계 정보 응답 DTO / Statistics Response DTO
 *
 * KR: 시스템 전체 통계 정보
 * EN: System-wide statistics information
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatsResponse {

    /**
     * 전체 논문 수 / Total number of articles
     */
    private long totalArticles;

    /**
     * 벡터화된 논문 수 / Number of vectorized articles
     */
    private long totalVectors;

    /**
     * 벡터화 비율 (%) / Vectorization rate (%)
     */
    private String vectorizationRate;

    /**
     * 벡터화 대기 중인 논문 수 / Number of articles pending vectorization
     */
    private long pendingVectorization;

    /**
     * 최근 추가된 논문 수 (24시간 이내) / Recently added articles (within 24 hours)
     */
    private long recentArticles;

    /**
     * 사용 중인 임베딩 모델 / Embedding model in use
     */
    private String embeddingModel;

    /**
     * 임베딩 차원 수 / Embedding dimensions
     */
    private Integer embeddingDimensions;

    /**
     * 벡터화 비율 계산 / Calculate vectorization rate
     *
     * @param totalArticles 전체 논문 수 / Total articles
     * @param totalVectors 벡터화된 논문 수 / Total vectors
     * @return 벡터화 비율 (%) / Vectorization rate (%)
     */
    public static String calculateVectorizationRate(long totalArticles, long totalVectors) {
        if (totalArticles == 0) {
            return "0.00%";
        }

        double rate = (double) totalVectors / totalArticles * 100.0;
        return String.format("%.2f%%", rate);
    }

    /**
     * 대기 중인 벡터화 수 계산 / Calculate pending vectorization
     *
     * @param totalArticles 전체 논문 수 / Total articles
     * @param totalVectors 벡터화된 논문 수 / Total vectors
     * @return 대기 중인 벡터화 수 / Pending vectorization count
     */
    public static long calculatePendingVectorization(long totalArticles, long totalVectors) {
        return Math.max(0, totalArticles - totalVectors);
    }
}
