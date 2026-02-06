package io.brillianttiger.bio.datacollector.batch;

import io.brillianttiger.bio.datacollector.batch.processor.PubmedProcessor;
import io.brillianttiger.bio.datacollector.batch.reader.PubmedXmlItemReader;
import io.brillianttiger.bio.datacollector.batch.writer.PubmedItemWriter;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedArticleDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedQueryService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.modulith.events.config.EventExternalizationAutoConfiguration;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;

import java.nio.file.Paths;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 배치 Job 실행 테스트 / Batch Job Execution Test
 *
 * KR: 실제 배치 파이프라인을 실행하여 검증
 * EN: Execute and validate actual batch pipeline
 */
@SpringBootTest
@EnableAutoConfiguration(
    exclude = EventExternalizationAutoConfiguration.class,
    excludeName = "org.springframework.modulith.events.jpa.JpaEventPublicationAutoConfiguration"
)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class BatchJobExecutionTest {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job testPubmedJob;

    @Autowired
    private PubmedQueryService queryService;

    @MockBean
    private EmbeddingModel embeddingModel;

    @Test
    @Disabled("Test bean configuration needs to be completed")
    void executeBatchJobWithSampleData() throws Exception {
        System.out.println("\n==============================================");
        System.out.println("🚀 배치 Job 실행 시작");
        System.out.println("==============================================\n");

        // 배치 실행 / Execute batch
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("time", System.currentTimeMillis())
                .toJobParameters();

        JobExecution jobExecution = jobLauncher.run(testPubmedJob, jobParameters);

        System.out.println("\n==============================================");
        System.out.println("✅ 배치 Job 실행 완료");
        System.out.println("==============================================");
        System.out.println("Job Status: " + jobExecution.getStatus());
        System.out.println("Exit Status: " + jobExecution.getExitStatus());
        System.out.println("Start Time: " + jobExecution.getStartTime());
        System.out.println("End Time: " + jobExecution.getEndTime());
        System.out.println("==============================================\n");

        // 배치 성공 검증 / Verify batch success
        assertThat(jobExecution.getStatus().toString()).isEqualTo("COMPLETED");

        // 저장된 데이터 확인 / Verify saved data
        long articleCount = queryService.count();
        System.out.println("📊 총 저장된 논문 수: " + articleCount);

        assertThat(articleCount).isGreaterThan(0);

        // PMID 38000001 논문 확인 / Check specific article
        var article = queryService.findById(38000001L);
        assertThat(article).isPresent();

        System.out.println("\n✅ 배치 처리 검증 완료!");
        System.out.println("   - 논문 저장: " + articleCount + "개");
        System.out.println("   - PMID 38000001 확인: OK");
    }

    @Configuration
    static class TestBatchConfig {

        @Bean
        public PubmedXmlItemReader pubmedXmlItemReader() throws Exception {
            PubmedXmlItemReader reader = new PubmedXmlItemReader();
            // 샘플 XML 파일 설정 / Set sample XML file
            reader.setFiles(List.of(
                Paths.get("src/test/resources/pubmed-sample/sample01.xml")
            ));
            return reader;
        }

        @Bean
        public Job testPubmedJob(
                JobRepository jobRepository,
                PlatformTransactionManager transactionManager,
                PubmedXmlItemReader pubmedXmlItemReader,
                PubmedProcessor pubmedProcessor,
                PubmedItemWriter pubmedItemWriter) throws Exception {

            return new JobBuilder("testPubmedJob", jobRepository)
                    .start(new StepBuilder("processTestXmlStep", jobRepository)
                            .<PubmedArticleDto, PubmedArticleDto>chunk(10, transactionManager)
                            .reader(pubmedXmlItemReader)
                            .processor(pubmedProcessor)
                            .writer(pubmedItemWriter)
                            .build())
                    .build();
        }
    }
}
