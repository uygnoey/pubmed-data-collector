package io.brillianttiger.bio.datacollector.ftp.service;

import io.brillianttiger.bio.datacollector.ftp.api.FtpFileDownloadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * FTP 파일 다운로드 서비스 구현체 / FTP file download service implementation
 *
 * KR: 실제 FTP 다운로드 로직을 담당하는 서비스
 * EN: Service responsible for actual FTP download logic
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FtpFileDownloadServiceImpl implements FtpFileDownloadService {

    private final FtpDownloadService ftpDownloadService;

    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final long INITIAL_RETRY_DELAY_MS = 1000;

    @Override
    public List<Path> downloadBaselineFiles() {
        return downloadWithRetry(() -> {
            log.info("Downloading baseline files from PubMed FTP");
            return ftpDownloadService.downloadBaselineFiles();
        }, "baseline files");
    }

    @Override
    public List<Path> downloadUpdateFiles() {
        return downloadWithRetry(() -> {
            log.info("Downloading update files from PubMed FTP");
            return ftpDownloadService.downloadUpdateFiles();
        }, "update files");
    }

    /**
     * 재시도 로직을 포함한 다운로드 / Download with retry logic
     *
     * KR: Exponential backoff 방식으로 재시도
     * EN: Retry with exponential backoff
     *
     * @param downloadOperation 다운로드 작업 / Download operation
     * @param description 작업 설명 / Operation description
     * @return 다운로드된 파일 목록 / List of downloaded files
     */
    private List<Path> downloadWithRetry(DownloadOperation downloadOperation, String description) {
        int attempt = 0;
        long delay = INITIAL_RETRY_DELAY_MS;

        while (attempt < MAX_RETRY_ATTEMPTS) {
            try {
                if (attempt > 0) {
                    log.info("Retry attempt {} for downloading {}", attempt, description);
                }
                return downloadOperation.execute();

            } catch (IOException e) {
                attempt++;
                if (attempt >= MAX_RETRY_ATTEMPTS) {
                    log.error("Failed to download {} after {} attempts", description, MAX_RETRY_ATTEMPTS, e);
                    throw new RuntimeException("Failed to download " + description + " after " + MAX_RETRY_ATTEMPTS + " attempts", e);
                }

                log.warn("Download failed (attempt {}/{}): {} - Retrying in {}ms",
                        attempt, MAX_RETRY_ATTEMPTS, e.getMessage(), delay);

                try {
                    Thread.sleep(delay);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Download retry interrupted", ie);
                }

                // Exponential backoff
                delay *= 2;
            }
        }

        throw new RuntimeException("Download failed for " + description);
    }

    @FunctionalInterface
    private interface DownloadOperation {
        List<Path> execute() throws IOException;
    }
}
