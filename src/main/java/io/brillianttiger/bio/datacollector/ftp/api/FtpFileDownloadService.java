package io.brillianttiger.bio.datacollector.ftp.api;

import java.nio.file.Path;
import java.util.List;

/**
 * FTP 파일 다운로드 서비스 인터페이스 / FTP file download service interface
 *
 * KR: 다른 모듈에서 FTP 파일을 다운로드하기 위한 공개 API
 * EN: Public API for downloading FTP files from other modules
 */
public interface FtpFileDownloadService {

    /**
     * PubMed Baseline 파일 다운로드 / Download PubMed baseline files
     *
     * @return 다운로드된 파일 경로 목록 / List of downloaded file paths
     */
    List<Path> downloadBaselineFiles();

    /**
     * PubMed Update 파일 다운로드 / Download PubMed update files
     *
     * @return 다운로드된 파일 경로 목록 / List of downloaded file paths
     */
    List<Path> downloadUpdateFiles();
}
