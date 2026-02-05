package io.brillianttiger.bio.datacollector.ftp.client;

import io.brillianttiger.bio.datacollector.ftp.config.FtpProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;
import org.springframework.stereotype.Component;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * FTP 클라이언트 / FTP Client
 *
 * KR: NCBI PubMed FTP 서버와 통신하는 클라이언트
 * EN: Client for communicating with NCBI PubMed FTP server
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FtpClient {

    private final FtpProperties ftpProperties;

    /**
     * FTP 연결 생성 / Create FTP connection
     *
     * KR: FTP 서버에 연결하고 설정을 초기화
     * EN: Connect to FTP server and initialize settings
     *
     * @return FTPClient 인스턴스 / FTPClient instance
     * @throws IOException 연결 실패 시 / On connection failure
     */
    public FTPClient connect() throws IOException {
        FTPClient ftpClient = new FTPClient();

        log.info("Connecting to FTP server: {}:{}", ftpProperties.getHost(), ftpProperties.getPort());
        ftpClient.connect(ftpProperties.getHost(), ftpProperties.getPort());

        int reply = ftpClient.getReplyCode();
        if (!FTPReply.isPositiveCompletion(reply)) {
            ftpClient.disconnect();
            throw new IOException("FTP server refused connection. Reply code: " + reply);
        }

        if (!ftpClient.login(ftpProperties.getUsername(), ftpProperties.getPassword())) {
            ftpClient.disconnect();
            throw new IOException("FTP login failed");
        }

        ftpClient.enterLocalPassiveMode();
        ftpClient.setFileType(FTP.BINARY_FILE_TYPE);

        log.info("Successfully connected to FTP server");
        return ftpClient;
    }

    /**
     * FTP 연결 종료 / Disconnect FTP connection
     *
     * KR: FTP 연결을 안전하게 종료
     * EN: Safely disconnect FTP connection
     *
     * @param ftpClient FTP 클라이언트 / FTP client
     */
    public void disconnect(FTPClient ftpClient) {
        if (ftpClient != null && ftpClient.isConnected()) {
            try {
                ftpClient.logout();
                ftpClient.disconnect();
                log.info("FTP connection closed");
            } catch (IOException e) {
                log.error("Error disconnecting FTP", e);
            }
        }
    }

    /**
     * 디렉토리 내 파일 목록 조회 / List files in directory
     *
     * KR: 특정 디렉토리의 모든 XML.gz 파일 목록 반환
     * EN: Returns all XML.gz files in specified directory
     *
     * @param ftpClient FTP 클라이언트 / FTP client
     * @param remotePath 원격 디렉토리 경로 / Remote directory path
     * @return 파일명 리스트 / List of file names
     * @throws IOException 조회 실패 시 / On listing failure
     */
    public List<String> listFiles(FTPClient ftpClient, String remotePath) throws IOException {
        log.info("Listing files in: {}", remotePath);

        FTPFile[] files = ftpClient.listFiles(remotePath);
        List<String> fileNames = new ArrayList<>();

        for (FTPFile file : files) {
            if (file.isFile() && file.getName().endsWith(".xml.gz")) {
                fileNames.add(file.getName());
            }
        }

        log.info("Found {} XML.gz files", fileNames.size());
        return fileNames;
    }

    /**
     * 파일 다운로드 / Download file
     *
     * KR: FTP 서버에서 파일을 로컬 디렉토리로 다운로드
     * EN: Download file from FTP server to local directory
     *
     * @param ftpClient FTP 클라이언트 / FTP client
     * @param remoteFilePath 원격 파일 경로 / Remote file path
     * @param localFilePath 로컬 파일 경로 / Local file path
     * @return 다운로드 성공 여부 / Download success status
     * @throws IOException 다운로드 실패 시 / On download failure
     */
    public boolean downloadFile(FTPClient ftpClient, String remoteFilePath, String localFilePath)
            throws IOException {

        Path localPath = Paths.get(localFilePath);
        Files.createDirectories(localPath.getParent());

        log.info("Downloading: {} -> {}", remoteFilePath, localFilePath);

        try (FileOutputStream fos = new FileOutputStream(localFilePath)) {
            boolean success = ftpClient.retrieveFile(remoteFilePath, fos);

            if (success) {
                long fileSize = Files.size(localPath);
                log.info("Download completed. File size: {} bytes", fileSize);
            } else {
                log.error("Download failed: {}", remoteFilePath);
            }

            return success;
        }
    }
}
