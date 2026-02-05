package io.brillianttiger.bio.datacollector.pubmed.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 배치 실행 이력 DTO / Batch execution history DTO
 *
 * KR: 배치 실행 이력 데이터 전송 객체
 * EN: Batch execution history data transfer object
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchExecutionHistoryDto {
    private Long id;
    private String batchType;
    private String fileName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer durationSeconds;
    private String status;
    private Integer totalRecords;
    private Integer successRecords;
    private Integer failedRecords;
    private String errorMessage;
    private String errorStackTrace;
    private Long springBatchJobExecutionId;
}
