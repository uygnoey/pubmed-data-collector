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

    @Override
    public List<Path> downloadBaselineFiles() {
        try {
            log.info("Downloading baseline files from PubMed FTP");
            return ftpDownloadService.downloadBaselineFiles();
        } catch (IOException e) {
            log.error("Failed to download baseline files", e);
            throw new RuntimeException("Failed to download baseline files", e);
        }
    }

    @Override
    public List<Path> downloadUpdateFiles() {
        try {
            log.info("Downloading update files from PubMed FTP");
            return ftpDownloadService.downloadUpdateFiles();
        } catch (IOException e) {
            log.error("Failed to download update files", e);
            throw new RuntimeException("Failed to download update files", e);
        }
    }
}
