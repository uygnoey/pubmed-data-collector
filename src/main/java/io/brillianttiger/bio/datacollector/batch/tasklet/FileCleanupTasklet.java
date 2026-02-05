package io.brillianttiger.bio.datacollector.batch.tasklet;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * 파일 정리 Tasklet / File Cleanup Tasklet
 *
 * KR: 처리 완료된 파일을 삭제하는 Tasklet
 * EN: Tasklet for deleting processed files
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FileCleanupTasklet implements Tasklet {

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("Starting file cleanup");

        // ExecutionContext에서 다운로드된 파일 목록 가져오기 / Get downloaded file list from ExecutionContext
        @SuppressWarnings("unchecked")
        List<Path> downloadedFiles = (List<Path>) chunkContext.getStepContext()
                .getStepExecution()
                .getJobExecution()
                .getExecutionContext()
                .get("downloadedFiles");

        if (downloadedFiles == null || downloadedFiles.isEmpty()) {
            log.warn("No files to clean up");
            return RepeatStatus.FINISHED;
        }

        int deletedCount = 0;

        for (Path file : downloadedFiles) {
            try {
                if (Files.exists(file)) {
                    Files.delete(file);
                    deletedCount++;
                    log.debug("Deleted file: {}", file);
                }
            } catch (Exception e) {
                log.error("Failed to delete file: {}", file, e);
            }
        }

        log.info("File cleanup completed. Deleted {} files", deletedCount);
        contribution.incrementWriteCount(deletedCount);

        return RepeatStatus.FINISHED;
    }
}
