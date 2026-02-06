package io.brillianttiger.bio.datacollector.batch;

import io.brillianttiger.bio.datacollector.batch.reader.PubmedXmlItemReader;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedArticleDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedQueryService;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedStorageService;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.modulith.events.config.EventExternalizationAutoConfiguration;
import org.springframework.test.context.ActiveProfiles;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 간단한 배치 실행 테스트 / Simple Batch Execution Test
 *
 * KR: Reader → Storage 파이프라인 직접 실행
 * EN: Direct execution of Reader → Storage pipeline
 */
@SpringBootTest
@EnableAutoConfiguration(
    exclude = EventExternalizationAutoConfiguration.class,
    excludeName = "org.springframework.modulith.events.jpa.JpaEventPublicationAutoConfiguration"
)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class SimpleBatchExecutionTest {

    @Autowired
    private PubmedStorageService storageService;

    @Autowired
    private PubmedQueryService queryService;

    @MockBean
    private EmbeddingModel embeddingModel;

    @Test
    void executeSimpleBatchPipeline() throws Exception {
        System.out.println("\n==============================================");
        System.out.println("🚀 배치 파이프라인 실행 시작");
        System.out.println("==============================================\n");

        // Step 1: XML 파일 읽기 / Read XML files
        System.out.println("📖 Step 1: XML 파일 파싱 중...");
        PubmedXmlItemReader reader = new PubmedXmlItemReader();
        reader.setFiles(List.of(
            Paths.get("src/test/resources/pubmed-sample/sample01.xml")
        ));

        List<PubmedArticleDto> articles = new ArrayList<>();
        PubmedArticleDto article;
        while ((article = reader.read()) != null) {
            articles.add(article);
        }

        System.out.println("✅ 파싱 완료: " + articles.size() + "개 논문\n");

        // Step 2: DB 저장 / Save to database
        System.out.println("💾 Step 2: 데이터베이스 저장 중...");
        int savedCount = 0;
        for (PubmedArticleDto dto : articles) {
            storageService.saveArticle(dto);
            savedCount++;

            System.out.println("   ✓ 저장 완료: PMID " + dto.getPmid() +
                             " - " + dto.getArticleTitle());
        }

        System.out.println("\n✅ 저장 완료: " + savedCount + "개 논문\n");

        // Step 3: 검증 / Verification
        System.out.println("🔍 Step 3: 저장 검증 중...");
        long totalCount = queryService.count();
        System.out.println("   총 논문 수: " + totalCount + "개");

        assertThat(totalCount).isGreaterThanOrEqualTo(savedCount);

        // 상세 검증 / Detailed verification
        for (PubmedArticleDto dto : articles) {
            var savedArticle = queryService.findById(dto.getPmid());
            assertThat(savedArticle).isPresent();
            assertThat(savedArticle.get().getArticleTitle()).isEqualTo(dto.getArticleTitle());

            System.out.println("   ✓ 검증 완료: PMID " + dto.getPmid());
        }

        System.out.println("\n==============================================");
        System.out.println("🎉 배치 파이프라인 실행 완료!");
        System.out.println("==============================================");
        System.out.println("처리된 논문: " + savedCount + "개");
        System.out.println("저장 검증: 통과");
        System.out.println("==============================================\n");

        System.out.println("📊 PostgreSQL에서 데이터 확인:");
        System.out.println("   PGPASSWORD=postgres psql -h localhost -U postgres -d pubmed_db");
        System.out.println("   SELECT pmid, article_title FROM pubmed_article;");
    }
}
