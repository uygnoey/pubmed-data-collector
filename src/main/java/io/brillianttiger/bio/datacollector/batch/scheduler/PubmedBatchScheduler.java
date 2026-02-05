package io.brillianttiger.bio.datacollector.batch.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * PubMed Batch 스케줄러 / PubMed Batch Scheduler
 *
 * KR: PubMed 데이터 수집 배치 작업을 스케줄링하는 컴포넌트
 * EN: Component for scheduling PubMed data collection batch jobs
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PubmedBatchScheduler {

    private final JobLauncher jobLauncher;

    @Qualifier("pubmedUpdateJob")
    private final Job pubmedUpdateJob;

    @Qualifier("pubmedBaselineJob")
    private final Job pubmedBaselineJob;

    /**
     * 일일 Update 파일 수집 스케줄러 / Daily update file collection scheduler
     *
     * KR: 매일 새벽 1시에 PubMed Update 파일을 다운로드하고 처리
     * EN: Download and process PubMed update files daily at 1 AM
     *
     * Cron: "0 0 1 * * ?" - 매일 새벽 1시 / Every day at 1 AM
     */
    @Scheduled(cron = "${batch.schedule.update-cron}")
    public void scheduleUpdateJob() {
        log.info("Starting scheduled PubMed update job at {}", LocalDateTime.now());

        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("jobName", "pubmedUpdateJob")
                    .addLong("executionTime", System.currentTimeMillis())
                    .toJobParameters();

            jobLauncher.run(pubmedUpdateJob, jobParameters);

            log.info("PubMed update job completed successfully");

        } catch (Exception e) {
            log.error("Failed to execute PubMed update job", e);
        }
    }

    /**
     * Baseline 파일 수집 (수동 실행용) / Baseline file collection (for manual execution)
     *
     * KR: Baseline 파일 처리 Job (자동 실행 비활성화 상태)
     * EN: Baseline file processing job (auto-execution disabled)
     *
     * Note: baseline 파일은 수동으로 실행하거나 application.yaml에서 활성화 필요
     *       Manual execution required or enable in application.yaml
     */
    public void runBaselineJob() {
        log.info("Starting manual PubMed baseline job at {}", LocalDateTime.now());

        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("jobName", "pubmedBaselineJob")
                    .addLong("executionTime", System.currentTimeMillis())
                    .toJobParameters();

            jobLauncher.run(pubmedBaselineJob, jobParameters);

            log.info("PubMed baseline job completed successfully");

        } catch (Exception e) {
            log.error("Failed to execute PubMed baseline job", e);
        }
    }
}
