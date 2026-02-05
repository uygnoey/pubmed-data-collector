package io.brillianttiger.bio.datacollector.pubmed.api;

/**
 * 배치 실행 이력 서비스 인터페이스 / Batch execution history service interface
 *
 * KR: 배치 실행 이력을 관리하기 위한 공개 API
 * EN: Public API for managing batch execution history
 */
public interface BatchHistoryService {

    /**
     * 배치 실행 이력 생성 / Create batch execution history
     *
     * @param history 배치 이력 DTO / Batch history DTO
     * @return 생성된 이력 ID / Created history ID
     */
    Long createHistory(BatchExecutionHistoryDto history);

    /**
     * 배치 실행 이력 업데이트 / Update batch execution history
     *
     * @param historyId 이력 ID / History ID
     * @param history 업데이트할 이력 데이터 / History data to update
     */
    void updateHistory(Long historyId, BatchExecutionHistoryDto history);

    /**
     * 배치 실행 이력 조회 / Get batch execution history
     *
     * @param historyId 이력 ID / History ID
     * @return 배치 이력 DTO / Batch history DTO
     */
    BatchExecutionHistoryDto getHistory(Long historyId);
}
