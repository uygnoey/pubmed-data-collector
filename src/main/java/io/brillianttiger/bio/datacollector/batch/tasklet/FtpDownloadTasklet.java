package io.brillianttiger.bio.datacollector.batch.tasklet;

import io.brillianttiger.bio.datacollector.ftp.api.FtpFileDownloadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.List;

/**
 * FTP 다운로드 Tasklet / FTP Download Tasklet
 *
 * KR: PubMed FTP에서 파일을 다운로드하는 Tasklet
 * EN: Tasklet for downloading files from PubMed FTP
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FtpDownloadTasklet implements Tasklet {

    private final FtpFileDownloadService ftpDownloadService;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        String jobName = chunkContext.getStepContext().getJobName();
        boolean isBaseline = jobName.contains("Baseline");

        log.info("Starting FTP download for job: {}", jobName);

        List<Path> downloadedFiles;

        if (isBaseline) {
            // Baseline 파일 다운로드 / Download baseline files
            downloadedFiles = ftpDownloadService.downloadBaselineFiles();
            log.info("Downloaded {} baseline files", downloadedFiles.size());
        } else {
            // Update 파일 다운로드 / Download update files
            downloadedFiles = ftpDownloadService.downloadUpdateFiles();
            log.info("Downloaded {} update files", downloadedFiles.size());
        }

        // ExecutionContext에 다운로드된 파일 목록 저장 / Store downloaded file list in ExecutionContext
        chunkContext.getStepContext()
                .getStepExecution()
                .getJobExecution()
                .getExecutionContext()
                .put("downloadedFiles", downloadedFiles);

        // 다운로드된 파일 수를 read count로 설정 / Set downloaded file count as read count
        for (int i = 0; i < downloadedFiles.size(); i++) {
            contribution.incrementReadCount();
        }

        return RepeatStatus.FINISHED;
    }
}
