package io.brillianttiger.bio.datacollector.ftp.service;

import io.brillianttiger.bio.datacollector.ftp.client.FtpClient;
import io.brillianttiger.bio.datacollector.ftp.config.FtpProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.net.ftp.FTPClient;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * FTP 다운로드 서비스 / FTP Download Service
 *
 * KR: PubMed baseline 및 update 파일 다운로드를 처리하는 서비스
 * EN: Service handling PubMed baseline and update file downloads
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FtpDownloadService {

    private final FtpClient ftpClient;
    private final FtpProperties ftpProperties;
    private final FileDecompressionService decompressionService;

    /**
     * Baseline 파일 다운로드 / Download baseline files
     *
     * KR: PubMed baseline 전체 파일을 다운로드하고 압축 해제
     * EN: Download and decompress all PubMed baseline files
     *
     * @return 다운로드된 XML 파일 경로 리스트 / List of downloaded XML file paths
     * @throws IOException 다운로드 실패 시 / On download failure
     */
    public List<Path> downloadBaselineFiles() throws IOException {
        log.info("Starting baseline files download");

        FTPClient client = null;
        List<Path> downloadedFiles = new ArrayList<>();

        try {
            client = ftpClient.connect();
            List<String> fileNames = ftpClient.listFiles(client, ftpProperties.getBaselinePath());

            for (String fileName : fileNames) {
                String remotePath = ftpProperties.getBaselinePath() + "/" + fileName;
                String localPath = ftpProperties.getLocalTempDir() + "/baseline/" + fileName;

                if (ftpClient.downloadFile(client, remotePath, localPath)) {
                    // 압축 해제 / Decompress
                    Path xmlPath = decompressionService.decompress(Paths.get(localPath));
                    downloadedFiles.add(xmlPath);
                }
            }

            log.info("Baseline download completed. Total files: {}", downloadedFiles.size());
            return downloadedFiles;

        } finally {
            ftpClient.disconnect(client);
        }
    }

    /**
     * Update 파일 다운로드 / Download update files
     *
     * KR: PubMed 일일 업데이트 파일을 다운로드하고 압축 해제
     * EN: Download and decompress daily PubMed update files
     *
     * @return 다운로드된 XML 파일 경로 리스트 / List of downloaded XML file paths
     * @throws IOException 다운로드 실패 시 / On download failure
     */
    public List<Path> downloadUpdateFiles() throws IOException {
        log.info("Starting update files download");

        FTPClient client = null;
        List<Path> downloadedFiles = new ArrayList<>();

        try {
            client = ftpClient.connect();
            List<String> fileNames = ftpClient.listFiles(client, ftpProperties.getUpdatePath());

            for (String fileName : fileNames) {
                String remotePath = ftpProperties.getUpdatePath() + "/" + fileName;
                String localPath = ftpProperties.getLocalTempDir() + "/update/" + fileName;

                if (ftpClient.downloadFile(client, remotePath, localPath)) {
                    // 압축 해제 / Decompress
                    Path xmlPath = decompressionService.decompress(Paths.get(localPath));
                    downloadedFiles.add(xmlPath);
                }
            }

            log.info("Update download completed. Total files: {}", downloadedFiles.size());
            return downloadedFiles;

        } finally {
            ftpClient.disconnect(client);
        }
    }

    /**
     * 특정 파일 다운로드 / Download specific file
     *
     * KR: 지정된 단일 파일을 다운로드하고 압축 해제
     * EN: Download and decompress a specific single file
     *
     * @param fileName 파일명 / File name
     * @param isBaseline baseline 파일 여부 / Whether it's a baseline file
     * @return 압축 해제된 XML 파일 경로 / Decompressed XML file path
     * @throws IOException 다운로드 실패 시 / On download failure
     */
    public Path downloadSingleFile(String fileName, boolean isBaseline) throws IOException {
        log.info("Downloading single file: {}", fileName);

        FTPClient client = null;

        try {
            client = ftpClient.connect();

            String remotePath = (isBaseline ? ftpProperties.getBaselinePath() : ftpProperties.getUpdatePath())
                    + "/" + fileName;
            String localPath = ftpProperties.getLocalTempDir() + "/"
                    + (isBaseline ? "baseline" : "update") + "/" + fileName;

            if (ftpClient.downloadFile(client, remotePath, localPath)) {
                return decompressionService.decompress(Paths.get(localPath));
            } else {
                throw new IOException("Failed to download file: " + fileName);
            }

        } finally {
            ftpClient.disconnect(client);
        }
    }
}
