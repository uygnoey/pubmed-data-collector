package io.brillianttiger.bio.datacollector.batch.runner;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * PubMed Baseline Batch Runner / PubMed Baseline 배치 실행기
 *
 * KR: 애플리케이션 시작 시 PubMed Baseline 배치를 실행하는 Runner
 * EN: Runner that executes PubMed Baseline batch on application startup
 *
 * Usage: java -jar app.jar --batch.run.baseline=true
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "batch.run.baseline", havingValue = "true")
public class PubmedBaselineBatchRunner implements CommandLineRunner {

    private final JobLauncher jobLauncher;

    @Qualifier("pubmedBaselineJob")
    private final Job pubmedBaselineJob;

    @Override
    public void run(String... args) throws Exception {
        log.info("==============================================");
        log.info("🚀 Starting PubMed Baseline Batch Job");
        log.info("==============================================");
        log.info("⚠️  WARNING: This will download ~1,500 baseline files");
        log.info("    Expected duration: 10-12 hours");
        log.info("    Required disk space: 10GB+");
        log.info("==============================================");

        long startTime = System.currentTimeMillis();

        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("jobName", "pubmedBaselineJob")
                    .addLong("executionTime", System.currentTimeMillis())
                    .toJobParameters();

            var jobExecution = jobLauncher.run(pubmedBaselineJob, jobParameters);

            long endTime = System.currentTimeMillis();
            long durationSec = (endTime - startTime) / 1000;
            long durationMin = durationSec / 60;
            long durationHour = durationMin / 60;

            log.info("==============================================");
            log.info("✅ PubMed Baseline Batch Job Completed");
            log.info("==============================================");
            log.info("Job Status: {}", jobExecution.getStatus());
            log.info("Exit Status: {}", jobExecution.getExitStatus());
            log.info("Duration: {}시간 {}분 {}초", durationHour, durationMin % 60, durationSec % 60);
            log.info("==============================================");

        } catch (Exception e) {
            log.error("❌ Failed to execute PubMed Baseline Batch Job", e);
            throw e;
        }
    }
}
