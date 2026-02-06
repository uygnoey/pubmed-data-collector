package io.brillianttiger.bio.datacollector;

import io.brillianttiger.bio.datacollector.batch.reader.PubmedXmlItemReader;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedArticleDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedQueryService;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedStorageService;
import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticle;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.modulith.events.config.EventExternalizationAutoConfiguration;
import org.springframework.test.context.ActiveProfiles;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 수동 데이터 삽입 테스트 / Manual Data Insert Test
 *
 * KR: DB에 실제로 데이터가 저장되는지 확인하기 위한 테스트
 * EN: Test to verify data is actually saved to DB
 */
@SpringBootTest
@EnableAutoConfiguration(
    exclude = EventExternalizationAutoConfiguration.class,
    excludeName = "org.springframework.modulith.events.jpa.JpaEventPublicationAutoConfiguration"
)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class ManualDataInsertTest {

    @Autowired
    private PubmedStorageService storageService;

    @Autowired
    private PubmedQueryService queryService;

    @MockBean
    private EmbeddingModel embeddingModel;

    @Test
    void insertSampleDataToDatabase() throws Exception {
        // Given: 샘플 XML 파일 / Sample XML file
        Path sampleXmlPath = Paths.get("src/test/resources/pubmed-sample/sample01.xml");
        assertThat(Files.exists(sampleXmlPath))
            .as("Sample XML file should exist")
            .isTrue();

        // When: XML 파싱 / Parse XML
        PubmedXmlItemReader reader = new PubmedXmlItemReader();
        reader.setFiles(List.of(sampleXmlPath));

        List<PubmedArticleDto> articles = new ArrayList<>();
        PubmedArticleDto article;
        while ((article = reader.read()) != null) {
            articles.add(article);
        }

        assertThat(articles).hasSize(1);

        // DB에 저장 (트랜잭션 없이) / Save to DB (without transaction)
        PubmedArticleDto dto = articles.get(0);
        storageService.saveArticle(dto);

        System.out.println("\n==============================================");
        System.out.println("✅ 데이터 저장 완료!");
        System.out.println("==============================================");
        System.out.println("PMID: " + dto.getPmid());
        System.out.println("Title: " + dto.getArticleTitle());
        System.out.println("Authors: " + dto.getAuthors().size() + "명");
        System.out.println("MeSH Terms: " + dto.getMeshHeadings().size() + "개");
        System.out.println("Keywords: " + dto.getKeywords().size() + "개");
        System.out.println("==============================================\n");

        // Then: DB에서 조회 / Query from DB
        PubmedArticle savedArticle = queryService.findById(dto.getPmid())
            .orElseThrow(() -> new AssertionError("Article should be saved"));

        assertThat(savedArticle.getPmid()).isEqualTo(dto.getPmid());
        assertThat(savedArticle.getArticleTitle()).isEqualTo(dto.getArticleTitle());

        System.out.println("✅ DB 조회 검증 완료!");
        System.out.println("저장된 데이터를 PostgreSQL에서 확인할 수 있습니다:");
        System.out.println("  psql -h localhost -U postgres -d pubmed_db");
        System.out.println("  SELECT * FROM pubmed_article WHERE pmid = " + dto.getPmid() + ";");
    }
}
