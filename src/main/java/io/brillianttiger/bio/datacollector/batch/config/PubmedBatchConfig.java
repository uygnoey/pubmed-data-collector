package io.brillianttiger.bio.datacollector.batch.config;

import io.brillianttiger.bio.datacollector.batch.listener.BatchExecutionHistoryListener;
import io.brillianttiger.bio.datacollector.batch.processor.PubmedProcessor;
import io.brillianttiger.bio.datacollector.batch.reader.PubmedXmlItemReader;
import io.brillianttiger.bio.datacollector.batch.tasklet.FileCleanupTasklet;
import io.brillianttiger.bio.datacollector.batch.tasklet.FtpDownloadTasklet;
import io.brillianttiger.bio.datacollector.batch.tasklet.VectorizeTasklet;
import io.brillianttiger.bio.datacollector.batch.writer.PubmedItemWriter;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedArticleDto;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * PubMed Batch Job 설정 / PubMed Batch Job Configuration
 *
 * KR: PubMed 데이터 수집 배치 작업 설정
 * EN: PubMed data collection batch job configuration
 */
@Configuration
@RequiredArgsConstructor
public class PubmedBatchConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final BatchExecutionHistoryListener batchExecutionHistoryListener;

    @Value("${batch.chunk-size:1000}")
    private int chunkSize;

    /**
     * PubMed Update Job
     *
     * KR: 일일 업데이트 파일 처리 Job (FTP → DB 저장 → 벡터화)
     * EN: Daily update files processing job (FTP → DB save → Vectorization)
     */
    @Bean
    public Job pubmedUpdateJob(
            FtpDownloadTasklet ftpDownloadTasklet,
            PubmedXmlItemReader xmlItemReader,
            PubmedProcessor pubmedProcessor,
            PubmedItemWriter pubmedItemWriter,
            VectorizeTasklet vectorizeTasklet,
            FileCleanupTasklet fileCleanupTasklet) {

        return new JobBuilder("pubmedUpdateJob", jobRepository)
                .listener(batchExecutionHistoryListener)
                .start(downloadUpdateFilesStep(ftpDownloadTasklet))
                .next(processUpdateFilesStep(xmlItemReader, pubmedProcessor, pubmedItemWriter))
                .next(vectorizeStep(vectorizeTasklet))
                .next(cleanupStep(fileCleanupTasklet))
                .build();
    }

    /**
     * PubMed Baseline Job
     *
     * KR: Baseline 전체 파일 처리 Job (FTP → DB 저장 → 벡터화)
     * EN: Baseline full files processing job (FTP → DB save → Vectorization)
     */
    @Bean
    public Job pubmedBaselineJob(
            FtpDownloadTasklet ftpDownloadTasklet,
            PubmedXmlItemReader xmlItemReader,
            PubmedProcessor pubmedProcessor,
            PubmedItemWriter pubmedItemWriter,
            VectorizeTasklet vectorizeTasklet,
            FileCleanupTasklet fileCleanupTasklet) {

        return new JobBuilder("pubmedBaselineJob", jobRepository)
                .listener(batchExecutionHistoryListener)
                .start(downloadBaselineFilesStep(ftpDownloadTasklet))
                .next(processBaselineFilesStep(xmlItemReader, pubmedProcessor, pubmedItemWriter))
                .next(vectorizeStep(vectorizeTasklet))
                .next(cleanupStep(fileCleanupTasklet))
                .build();
    }

    /**
     * Step 1: FTP에서 Update 파일 다운로드 / Download update files from FTP
     */
    private Step downloadUpdateFilesStep(FtpDownloadTasklet ftpDownloadTasklet) {
        return new StepBuilder("downloadUpdateFilesStep", jobRepository)
                .tasklet(ftpDownloadTasklet, transactionManager)
                .build();
    }

    /**
     * Step 1: FTP에서 Baseline 파일 다운로드 / Download baseline files from FTP
     */
    private Step downloadBaselineFilesStep(FtpDownloadTasklet ftpDownloadTasklet) {
        return new StepBuilder("downloadBaselineFilesStep", jobRepository)
                .tasklet(ftpDownloadTasklet, transactionManager)
                .build();
    }

    /**
     * Step 2: Update XML 파일 파싱 및 DB 저장 / Parse update XML files and save to DB
     */
    private Step processUpdateFilesStep(
            PubmedXmlItemReader xmlItemReader,
            PubmedProcessor pubmedProcessor,
            PubmedItemWriter pubmedItemWriter) {

        return new StepBuilder("processUpdateFilesStep", jobRepository)
                .<PubmedArticleDto, PubmedArticleDto>chunk(chunkSize, transactionManager)
                .reader(xmlItemReader)
                .processor(pubmedProcessor)
                .writer(pubmedItemWriter)
                .build();
    }

    /**
     * Step 2: Baseline XML 파일 파싱 및 DB 저장 / Parse baseline XML files and save to DB
     */
    private Step processBaselineFilesStep(
            PubmedXmlItemReader xmlItemReader,
            PubmedProcessor pubmedProcessor,
            PubmedItemWriter pubmedItemWriter) {

        return new StepBuilder("processBaselineFilesStep", jobRepository)
                .<PubmedArticleDto, PubmedArticleDto>chunk(chunkSize, transactionManager)
                .reader(xmlItemReader)
                .processor(pubmedProcessor)
                .writer(pubmedItemWriter)
                .build();
    }

    /**
     * Step 3: 논문 벡터화 및 벡터 DB 저장 / Vectorize articles and save to vector DB
     */
    private Step vectorizeStep(VectorizeTasklet vectorizeTasklet) {
        return new StepBuilder("vectorizeStep", jobRepository)
                .tasklet(vectorizeTasklet, transactionManager)
                .build();
    }

    /**
     * Step 4: 처리 완료된 파일 정리 / Clean up processed files
     */
    private Step cleanupStep(FileCleanupTasklet fileCleanupTasklet) {
        return new StepBuilder("cleanupStep", jobRepository)
                .tasklet(fileCleanupTasklet, transactionManager)
                .build();
    }
}
