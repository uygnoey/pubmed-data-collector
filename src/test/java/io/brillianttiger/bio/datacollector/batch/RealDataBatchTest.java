package io.brillianttiger.bio.datacollector.batch;

import io.brillianttiger.bio.datacollector.batch.tasklet.FtpDownloadTasklet;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageRequest;
import org.springframework.modulith.events.config.EventExternalizationAutoConfiguration;
import org.springframework.test.context.ActiveProfiles;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 실제 PubMed 데이터 배치 테스트 / Real PubMed Data Batch Test
 *
 * KR: FTP 다운로드부터 파싱, 저장까지 전체 파이프라인 실행
 * EN: Execute full pipeline from FTP download to parsing and storage
 */
@SpringBootTest
@EnableAutoConfiguration(
    exclude = EventExternalizationAutoConfiguration.class,
    excludeName = "org.springframework.modulith.events.jpa.JpaEventPublicationAutoConfiguration"
)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class RealDataBatchTest {

    @Autowired
    private FtpDownloadTasklet ftpDownloadTasklet;

    @Autowired
    private PubmedQueryService queryService;

    @MockBean
    private EmbeddingModel embeddingModel;

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job pubmedUpdateJob;

    @Autowired
    private io.brillianttiger.bio.datacollector.batch.reader.PubmedXmlItemReader xmlItemReader;

    @Autowired
    private io.brillianttiger.bio.datacollector.pubmed.api.PubmedStorageService storageService;

    @Test
    void downloadAndProcessRealPubmedData() throws Exception {
        System.out.println("\n==============================================");
        System.out.println("🚀 실제 PubMed Update 데이터 처리 시작");
        System.out.println("==============================================");
        System.out.println("⚠️  주의: 실제 NCBI FTP에서 파일을 다운로드합니다");
        System.out.println("    - 네트워크 연결 필요");
        System.out.println("    - 다운로드 시간 소요 (파일 크기에 따라)");
        System.out.println("    - 실제 데이터베이스에 저장");
        System.out.println("==============================================\n");

        // 배치 실행 전 현재 DB 상태 확인 / Check DB state before batch
        long beforeCount = queryService.count();
        System.out.println("📊 배치 실행 전 DB 논문 수: " + beforeCount + "개\n");

        // 배치 Job 실행 / Execute batch job
        System.out.println("🔄 Spring Batch Job 실행 중...");
        System.out.println("   Job: pubmedUpdateJob");
        System.out.println("   Steps:");
        System.out.println("   1. downloadUpdateFilesStep - FTP 다운로드");
        System.out.println("   2. processUpdateFilesStep - XML 파싱 및 DB 저장");
        System.out.println("   3. vectorizeStep - 벡터화 (EmbeddingModel mocked)");
        System.out.println("   4. cleanupStep - 파일 정리\n");

        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("time", System.currentTimeMillis())
                .toJobParameters();

        JobExecution jobExecution = jobLauncher.run(pubmedUpdateJob, jobParameters);

        System.out.println("\n==============================================");
        System.out.println("✅ 배치 Job 실행 완료");
        System.out.println("==============================================");
        System.out.println("Job Status: " + jobExecution.getStatus());
        System.out.println("Exit Status: " + jobExecution.getExitStatus());
        System.out.println("Start Time: " + jobExecution.getStartTime());
        System.out.println("End Time: " + jobExecution.getEndTime());

        if (jobExecution.getEndTime() != null && jobExecution.getStartTime() != null) {
            Duration duration = Duration.between(jobExecution.getStartTime(), jobExecution.getEndTime());
            long durationMs = duration.toMillis();
            long durationSec = duration.getSeconds();
            System.out.println("Duration: " + durationSec + "초 (" + durationMs + "ms)");
        }
        System.out.println("==============================================\n");

        // 배치 성공 검증 / Verify batch success
        assertThat(jobExecution.getStatus().toString()).isEqualTo("COMPLETED");

        // 배치 실행 후 DB 상태 확인 / Check DB state after batch
        long afterCount = queryService.count();
        long processedCount = afterCount - beforeCount;

        System.out.println("📊 배치 실행 후 결과:");
        System.out.println("   - 배치 전: " + beforeCount + "개");
        System.out.println("   - 배치 후: " + afterCount + "개");
        System.out.println("   - 처리된 논문: " + processedCount + "개\n");

        assertThat(afterCount).isGreaterThan(beforeCount);
        assertThat(processedCount).isGreaterThan(0);

        // 최근 저장된 논문 몇 개 확인 / Check some recently saved articles
        System.out.println("🔍 저장된 논문 샘플 확인:");
        var recentArticlesPage = queryService.findAll(PageRequest.of(0, 5));
        var recentArticles = recentArticlesPage.getContent();

        for (var article : recentArticles) {
            System.out.println("   ✓ PMID " + article.getPmid() + ": " +
                             (article.getArticleTitle().length() > 60
                                 ? article.getArticleTitle().substring(0, 60) + "..."
                                 : article.getArticleTitle()));
        }

        System.out.println("\n==============================================");
        System.out.println("🎉 실제 PubMed 데이터 처리 완료!");
        System.out.println("==============================================");
        System.out.println("📊 PostgreSQL에서 데이터 확인:");
        System.out.println("   PGPASSWORD=postgres psql -h localhost -U postgres -d pubmed_db");
        System.out.println("   SELECT pmid, article_title FROM pubmed_article ORDER BY pmid DESC LIMIT 10;");
        System.out.println("==============================================\n");
    }

    @Test
    void processDownloadedRealPubmedData() throws Exception {
        System.out.println("\n==============================================");
        System.out.println("🚀 다운로드된 실제 PubMed 데이터 처리 시작");
        System.out.println("==============================================\n");

        //  다운로드된 XML 파일 찾기 / Find downloaded XML files
        String downloadDir = "/var/folders/mf/d99pnv9s4pg5831gzx5l9rn80000gn/T/pubmed-data/update";
        Path downloadPath = Paths.get(downloadDir);

        if (!Files.exists(downloadPath)) {
            System.out.println("⚠️  다운로드 디렉토리가 없습니다: " + downloadDir);
            System.out.println("   먼저 FTP 다운로드를 실행하세요.");
            return;
        }

        List<Path> xmlFiles = Files.list(downloadPath)
                .filter(p -> p.toString().endsWith(".xml"))
                .limit(2) // 처음 2개 파일만 처리 / Process only first 2 files
                .collect(Collectors.toList());

        if (xmlFiles.isEmpty()) {
            System.out.println("⚠️  처리할 XML 파일이 없습니다.");
            return;
        }

        System.out.println("📁 발견된 XML 파일: " + xmlFiles.size() + "개");
        for (Path file : xmlFiles) {
            System.out.println("   - " + file.getFileName() + " (" +
                             Files.size(file) / 1024 / 1024 + " MB)");
        }
        System.out.println();

        long beforeCount = queryService.count();
        System.out.println("📊 처리 전 DB 논문 수: " + beforeCount + "개\n");

        // XML 파싱 및 저장 / Parse XML and save to DB
        System.out.println("🔄 XML 파싱 및 DB 저장 시작...\n");

        xmlItemReader.setFiles(xmlFiles);

        int totalProcessed = 0;
        io.brillianttiger.bio.datacollector.pubmed.api.PubmedArticleDto article;

        while ((article = xmlItemReader.read()) != null) {
            storageService.saveArticle(article);
            totalProcessed++;

            if (totalProcessed % 100 == 0) {
                System.out.println("   처리 중: " + totalProcessed + "개 논문...");
            }
        }

        System.out.println("\n✅ 총 " + totalProcessed + "개 논문 처리 완료\n");

        long afterCount = queryService.count();
        long saved = afterCount - beforeCount;

        System.out.println("==============================================");
        System.out.println("📊 처리 결과");
        System.out.println("==============================================");
        System.out.println("처리 전: " + beforeCount + "개");
        System.out.println("처리 후: " + afterCount + "개");
        System.out.println("저장됨: " + saved + "개");
        System.out.println("==============================================\n");

        assertThat(saved).isGreaterThan(0);

        // 샘플 논문 확인 / Check sample articles
        System.out.println("🔍 저장된 논문 샘플:");
        var recentArticles = queryService.findAll(PageRequest.of(0, 5));
        for (var art : recentArticles.getContent()) {
            System.out.println("   ✓ PMID " + art.getPmid() + ": " +
                             (art.getArticleTitle().length() > 60
                                 ? art.getArticleTitle().substring(0, 60) + "..."
                                 : art.getArticleTitle()));
        }

        System.out.println("\n==============================================");
        System.out.println("🎉 실제 PubMed 데이터 처리 완료!");
        System.out.println("==============================================\n");
    }
}
