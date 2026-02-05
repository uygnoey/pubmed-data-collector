package io.brillianttiger.bio.datacollector.batch.listener;

import io.brillianttiger.bio.datacollector.pubmed.api.BatchExecutionHistoryDto;
import io.brillianttiger.bio.datacollector.pubmed.api.BatchHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Batch 실행 이력 Listener / Batch Execution History Listener
 *
 * KR: Batch Job 실행 전후에 이력을 기록하는 Listener
 * EN: Listener that records batch job execution history before and after execution
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BatchExecutionHistoryListener implements JobExecutionListener {

    private final BatchHistoryService batchHistoryService;

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("Starting batch job: {}", jobExecution.getJobInstance().getJobName());

        BatchExecutionHistoryDto history = BatchExecutionHistoryDto.builder()
                .batchType(jobExecution.getJobInstance().getJobName())
                .fileName("N/A") // Will be updated in afterJob
                .startTime(LocalDateTime.now())
                .status("RUNNING")
                .springBatchJobExecutionId(jobExecution.getId())
                .build();

        Long historyId = batchHistoryService.createHistory(history);

        // ExecutionContext에 history ID 저장 / Store history ID in ExecutionContext
        jobExecution.getExecutionContext().put("historyId", historyId);
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        Long historyId = jobExecution.getExecutionContext().getLong("historyId");

        if (historyId == null) {
            log.error("History ID not found in execution context");
            return;
        }

        BatchExecutionHistoryDto history = batchHistoryService.getHistory(historyId);
        LocalDateTime endTime = LocalDateTime.now();
        Duration duration = Duration.between(history.getStartTime(), endTime);

        // 성공/실패 레코드 수 계산 / Calculate success/failed record counts
        int successRecords = (int) jobExecution.getStepExecutions().stream()
                .mapToLong(step -> step.getWriteCount())
                .sum();

        int failedRecords = (int) jobExecution.getStepExecutions().stream()
                .mapToLong(step -> step.getReadCount() - step.getWriteCount())
                .sum();

        // 업데이트할 데이터 준비 / Prepare data to update
        BatchExecutionHistoryDto updateDto = BatchExecutionHistoryDto.builder()
                .endTime(endTime)
                .durationSeconds((int) duration.getSeconds())
                .status(jobExecution.getStatus().name())
                .successRecords(successRecords)
                .failedRecords(failedRecords)
                .totalRecords(successRecords + failedRecords)
                .build();

        // 에러 메시지 저장 / Save error message
        if (jobExecution.getStatus() == BatchStatus.FAILED) {
            jobExecution.getAllFailureExceptions().stream()
                    .findFirst()
                    .ifPresent(ex -> {
                        updateDto.setErrorMessage(ex.getMessage());
                        updateDto.setErrorStackTrace(getStackTrace(ex));
                    });
        }

        batchHistoryService.updateHistory(historyId, updateDto);

        log.info("Batch job completed: {} - Status: {} - Success: {} - Failed: {}",
                history.getBatchType(),
                updateDto.getStatus(),
                successRecords,
                failedRecords);
    }

    /**
     * Stack trace를 문자열로 변환 / Convert stack trace to string
     */
    private String getStackTrace(Throwable throwable) {
        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        throwable.printStackTrace(pw);
        return sw.toString();
    }
}
