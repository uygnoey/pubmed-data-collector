package io.brillianttiger.bio.datacollector.ftp.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.springframework.stereotype.Service;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 파일 압축 해제 서비스 / File Decompression Service
 *
 * KR: .gz 압축 파일을 해제하는 서비스
 * EN: Service for decompressing .gz files
 */
@Slf4j
@Service
public class FileDecompressionService {

    /**
     * GZIP 파일 압축 해제 / Decompress GZIP file
     *
     * KR: .gz 파일을 압축 해제하고 원본 파일을 삭제
     * EN: Decompress .gz file and delete original
     *
     * @param gzFilePath 압축 파일 경로 / Compressed file path
     * @return 압축 해제된 파일 경로 / Decompressed file path
     * @throws IOException 압축 해제 실패 시 / On decompression failure
     */
    public Path decompress(Path gzFilePath) throws IOException {
        if (!gzFilePath.toString().endsWith(".gz")) {
            log.warn("File is not .gz format: {}", gzFilePath);
            return gzFilePath;
        }

        String outputFileName = gzFilePath.toString().substring(0, gzFilePath.toString().length() - 3);
        Path outputPath = Path.of(outputFileName);

        log.info("Decompressing: {} -> {}", gzFilePath, outputPath);

        try (FileInputStream fis = new FileInputStream(gzFilePath.toFile());
             BufferedInputStream bis = new BufferedInputStream(fis);
             GzipCompressorInputStream gzis = new GzipCompressorInputStream(bis);
             FileOutputStream fos = new FileOutputStream(outputPath.toFile());
             BufferedOutputStream bos = new BufferedOutputStream(fos)) {

            byte[] buffer = new byte[8192];
            int len;
            long totalBytes = 0;

            while ((len = gzis.read(buffer)) != -1) {
                bos.write(buffer, 0, len);
                totalBytes += len;
            }

            log.info("Decompression completed. Output size: {} bytes", totalBytes);
        }

        // 원본 .gz 파일 삭제 / Delete original .gz file
        Files.deleteIfExists(gzFilePath);
        log.info("Deleted compressed file: {}", gzFilePath);

        return outputPath;
    }

    /**
     * 다중 파일 압축 해제 / Decompress multiple files
     *
     * KR: 여러 .gz 파일을 일괄 압축 해제
     * EN: Batch decompress multiple .gz files
     *
     * @param gzFilePaths 압축 파일 경로 리스트 / List of compressed file paths
     * @return 압축 해제된 파일 경로 리스트 / List of decompressed file paths
     * @throws IOException 압축 해제 실패 시 / On decompression failure
     */
    public java.util.List<Path> decompressMultiple(java.util.List<Path> gzFilePaths) throws IOException {
        log.info("Starting batch decompression for {} files", gzFilePaths.size());

        java.util.List<Path> decompressedPaths = new java.util.ArrayList<>();

        for (Path gzPath : gzFilePaths) {
            try {
                Path decompressed = decompress(gzPath);
                decompressedPaths.add(decompressed);
            } catch (IOException e) {
                log.error("Failed to decompress: {}", gzPath, e);
                throw e;
            }
        }

        log.info("Batch decompression completed. Total: {}", decompressedPaths.size());
        return decompressedPaths;
    }
}
