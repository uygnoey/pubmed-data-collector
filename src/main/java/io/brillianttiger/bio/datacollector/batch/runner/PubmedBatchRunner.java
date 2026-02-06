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
 * PubMed Batch Runner / PubMed 배치 실행기
 *
 * KR: 애플리케이션 시작 시 PubMed Update 배치를 실행하는 Runner
 * EN: Runner that executes PubMed Update batch on application startup
 *
 * Usage: java -jar app.jar --batch.run.update=true
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "batch.run.update", havingValue = "true")
public class PubmedBatchRunner implements CommandLineRunner {

    private final JobLauncher jobLauncher;

    @Qualifier("pubmedUpdateJob")
    private final Job pubmedUpdateJob;

    @Override
    public void run(String... args) throws Exception {
        log.info("==============================================");
        log.info("🚀 Starting PubMed Update Batch Job");
        log.info("==============================================");

        long startTime = System.currentTimeMillis();

        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("jobName", "pubmedUpdateJob")
                    .addLong("executionTime", System.currentTimeMillis())
                    .toJobParameters();

            var jobExecution = jobLauncher.run(pubmedUpdateJob, jobParameters);

            long endTime = System.currentTimeMillis();
            long durationSec = (endTime - startTime) / 1000;

            log.info("==============================================");
            log.info("✅ PubMed Update Batch Job Completed");
            log.info("==============================================");
            log.info("Job Status: {}", jobExecution.getStatus());
            log.info("Exit Status: {}", jobExecution.getExitStatus());
            log.info("Duration: {}초", durationSec);
            log.info("==============================================");

        } catch (Exception e) {
            log.error("❌ Failed to execute PubMed Update Batch Job", e);
            throw e;
        }
    }
}
