package io.brillianttiger.bio.datacollector.ftp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * FTP 서버 접속 설정 / FTP Server Connection Properties
 *
 * KR: application.yaml의 pubmed.ftp 설정을 매핑하는 설정 클래스
 * EN: Configuration class mapping pubmed.ftp settings from application.yaml
 */
@Data
@Component
@ConfigurationProperties(prefix = "pubmed.ftp")
public class FtpProperties {

    /**
     * FTP 서버 호스트 / FTP server host
     */
    private String host;

    /**
     * FTP 서버 포트 / FTP server port
     */
    private int port;

    /**
     * FTP 사용자명 / FTP username
     */
    private String username;

    /**
     * FTP 비밀번호 / FTP password
     */
    private String password;

    /**
     * Baseline 파일 경로 / Baseline files path
     */
    private String baselinePath;

    /**
     * Update 파일 경로 / Update files path
     */
    private String updatePath;

    /**
     * 로컬 임시 저장 디렉토리 / Local temporary storage directory
     */
    private String localTempDir;
}
