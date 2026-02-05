package io.brillianttiger.bio.datacollector.pubmed.service;

import io.brillianttiger.bio.datacollector.pubmed.api.BatchExecutionHistoryDto;
import io.brillianttiger.bio.datacollector.pubmed.api.BatchHistoryService;
import io.brillianttiger.bio.datacollector.pubmed.domain.BatchExecutionHistory;
import io.brillianttiger.bio.datacollector.pubmed.repository.BatchExecutionHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 배치 실행 이력 서비스 구현체 / Batch execution history service implementation
 *
 * KR: 배치 실행 이력 관리 서비스
 * EN: Batch execution history management service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BatchHistoryServiceImpl implements BatchHistoryService {

    private final BatchExecutionHistoryRepository repository;

    @Override
    @Transactional
    public Long createHistory(BatchExecutionHistoryDto dto) {
        BatchExecutionHistory entity = toEntity(dto);
        BatchExecutionHistory saved = repository.save(entity);
        log.info("Created batch execution history: id={}, batchType={}", saved.getId(), saved.getBatchType());
        return saved.getId();
    }

    @Override
    @Transactional
    public void updateHistory(Long historyId, BatchExecutionHistoryDto dto) {
        BatchExecutionHistory entity = repository.findById(historyId)
                .orElseThrow(() -> new IllegalArgumentException("Batch history not found: " + historyId));

        updateEntity(entity, dto);
        repository.save(entity);
        log.info("Updated batch execution history: id={}, status={}", historyId, dto.getStatus());
    }

    @Override
    @Transactional(readOnly = true)
    public BatchExecutionHistoryDto getHistory(Long historyId) {
        BatchExecutionHistory entity = repository.findById(historyId)
                .orElseThrow(() -> new IllegalArgumentException("Batch history not found: " + historyId));
        return toDto(entity);
    }

    private BatchExecutionHistory toEntity(BatchExecutionHistoryDto dto) {
        return BatchExecutionHistory.builder()
                .batchType(dto.getBatchType())
                .fileName(dto.getFileName())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .durationSeconds(dto.getDurationSeconds())
                .status(dto.getStatus())
                .totalRecords(dto.getTotalRecords())
                .successRecords(dto.getSuccessRecords())
                .failedRecords(dto.getFailedRecords())
                .errorMessage(dto.getErrorMessage())
                .errorStackTrace(dto.getErrorStackTrace())
                .springBatchJobExecutionId(dto.getSpringBatchJobExecutionId())
                .build();
    }

    private void updateEntity(BatchExecutionHistory entity, BatchExecutionHistoryDto dto) {
        if (dto.getEndTime() != null) entity.setEndTime(dto.getEndTime());
        if (dto.getDurationSeconds() != null) entity.setDurationSeconds(dto.getDurationSeconds());
        if (dto.getStatus() != null) entity.setStatus(dto.getStatus());
        if (dto.getTotalRecords() != null) entity.setTotalRecords(dto.getTotalRecords());
        if (dto.getSuccessRecords() != null) entity.setSuccessRecords(dto.getSuccessRecords());
        if (dto.getFailedRecords() != null) entity.setFailedRecords(dto.getFailedRecords());
        if (dto.getErrorMessage() != null) entity.setErrorMessage(dto.getErrorMessage());
        if (dto.getErrorStackTrace() != null) entity.setErrorStackTrace(dto.getErrorStackTrace());
    }

    private BatchExecutionHistoryDto toDto(BatchExecutionHistory entity) {
        return BatchExecutionHistoryDto.builder()
                .id(entity.getId())
                .batchType(entity.getBatchType())
                .fileName(entity.getFileName())
                .startTime(entity.getStartTime())
                .endTime(entity.getEndTime())
                .durationSeconds(entity.getDurationSeconds())
                .status(entity.getStatus())
                .totalRecords(entity.getTotalRecords())
                .successRecords(entity.getSuccessRecords())
                .failedRecords(entity.getFailedRecords())
                .errorMessage(entity.getErrorMessage())
                .errorStackTrace(entity.getErrorStackTrace())
                .springBatchJobExecutionId(entity.getSpringBatchJobExecutionId())
                .build();
    }
}
