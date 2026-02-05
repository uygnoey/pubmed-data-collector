package io.brillianttiger.bio.datacollector.batch;

import io.brillianttiger.bio.datacollector.pubmed.api.PubmedArticleDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedQueryService;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedStorageService;
import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticle;
import io.brillianttiger.bio.datacollector.batch.reader.PubmedXmlItemReader;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.modulith.events.config.EventExternalizationAutoConfiguration;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * PubMed Batch 통합 테스트 / PubMed Batch Integration Test
 *
 * KR: 전체 파이프라인(XML 파싱 → DTO 변환 → DB 저장)을 검증
 * EN: Validates the entire pipeline (XML parsing → DTO conversion → DB storage)
 */
@SpringBootTest(properties = {
    "spring.modulith.events.jdbc-schema-initialization.enabled=false"
})
@EnableAutoConfiguration(
    exclude = EventExternalizationAutoConfiguration.class,
    excludeName = "org.springframework.modulith.events.jpa.JpaEventPublicationAutoConfiguration"
)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Transactional
class PubmedBatchIntegrationTest {

    @Autowired
    private PubmedStorageService storageService;

    @Autowired
    private PubmedQueryService queryService;

    @MockBean
    private EmbeddingModel embeddingModel;

    @Test
    void testCompleteDataPipeline() throws Exception {
        // Given: 샘플 XML 파일 준비 / Prepare sample XML file
        Path sampleXmlPath = Paths.get("src/test/resources/pubmed-sample/sample01.xml");
        assertThat(Files.exists(sampleXmlPath))
            .as("Sample XML file should exist")
            .isTrue();

        // When: XML 파일 읽기 및 파싱 / Read and parse XML file
        PubmedXmlItemReader reader = new PubmedXmlItemReader();
        reader.setFiles(List.of(sampleXmlPath));

        List<PubmedArticleDto> articles = new ArrayList<>();
        PubmedArticleDto article;
        while ((article = reader.read()) != null) {
            articles.add(article);
        }

        // Then: 파싱 결과 검증 / Verify parsing results
        assertThat(articles).hasSize(1);

        PubmedArticleDto dto = articles.get(0);

        // 기본 정보 검증 / Verify basic information
        assertThat(dto.getPmid()).isEqualTo(38000001L);
        assertThat(dto.getArticleTitle()).contains("Sample Article for Testing");
        assertThat(dto.getAbstractText()).contains("sample abstract");

        // 저자 정보 검증 / Verify author information
        assertThat(dto.getAuthors()).hasSize(2);
        assertThat(dto.getAuthors().get(0).getLastName()).isEqualTo("Smith");
        assertThat(dto.getAuthors().get(0).getForeName()).isEqualTo("John");
        assertThat(dto.getAuthors().get(0).getAffiliations()).hasSize(1);
        assertThat(dto.getAuthors().get(0).getIdentifiers()).hasSize(1);

        // MeSH 정보 검증 / Verify MeSH information
        assertThat(dto.getMeshHeadings()).hasSize(3);
        assertThat(dto.getMeshHeadings().get(0).getDescriptorName()).contains("Test Descriptor A");
        assertThat(dto.getMeshHeadings().get(0).getQualifiers()).hasSize(2);

        // 키워드 검증 / Verify keywords
        assertThat(dto.getKeywords()).hasSize(3);
        assertThat(dto.getKeywords().get(0).getKeyword()).isEqualTo("Data Collection");

        // Grant 검증 / Verify grants
        assertThat(dto.getGrants()).hasSize(1);
        assertThat(dto.getGrants().get(0).getGrantId()).isEqualTo("TEST-001");

        // Chemical 검증 / Verify chemicals
        assertThat(dto.getChemicals()).hasSize(2);
        assertThat(dto.getChemicals().get(0).getNameOfSubstance()).contains("Test Chemical A");

        // PublicationType 검증 / Verify publication types
        assertThat(dto.getPublicationTypes()).hasSize(2);

        // ArticleId 검증 / Verify article IDs
        assertThat(dto.getArticleIds()).hasSize(3);

        // Reference 검증 / Verify references
        assertThat(dto.getReferences()).hasSize(2);

        // AbstractSection 검증 / Verify abstract sections
        assertThat(dto.getAbstractSections()).hasSize(4);

        // ArticleDate 검증 / Verify article dates
        assertThat(dto.getArticleDates()).hasSize(1);

        // Language 검증 / Verify languages
        assertThat(dto.getLanguages()).hasSize(1);
        assertThat(dto.getLanguages().get(0).getLanguage()).isEqualTo("eng");

        // ElocationId 검증 / Verify elocation IDs
        assertThat(dto.getElocationIds()).hasSize(1);

        System.out.println("✅ XML 파싱 검증 완료!");

        // When: DB에 저장 / Save to database
        storageService.saveArticle(dto);
        System.out.println("✅ DB 저장 완료!");

        // Then: DB에서 조회하여 검증 / Verify by querying from database
        PubmedArticle savedArticle = queryService.findById(38000001L)
            .orElseThrow(() -> new AssertionError("Article should be saved"));

        assertThat(savedArticle.getPmid()).isEqualTo(38000001L);
        assertThat(savedArticle.getArticleTitle()).contains("Sample Article for Testing");

        // 통계 확인 / Check statistics
        long totalCount = queryService.count();
        assertThat(totalCount).isGreaterThanOrEqualTo(1);

        System.out.println("✅ DB 조회 검증 완료!");
        System.out.println("📊 총 저장된 논문 수: " + totalCount);

        System.out.println("\n🎉 전체 파이프라인 테스트 성공!");
    }

    @Test
    void testXmlParsingPerformance() throws Exception {
        // Given
        Path sampleXmlPath = Paths.get("src/test/resources/pubmed-sample/sample01.xml");
        PubmedXmlItemReader reader = new PubmedXmlItemReader();
        reader.setFiles(List.of(sampleXmlPath));

        // When: 파싱 시간 측정 / Measure parsing time
        long startTime = System.currentTimeMillis();

        int count = 0;
        while (reader.read() != null) {
            count++;
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Then
        assertThat(count).isEqualTo(1);
        System.out.println("⏱️  파싱 시간: " + duration + "ms");
        System.out.println("✅ 성능 테스트 완료!");
    }
}
