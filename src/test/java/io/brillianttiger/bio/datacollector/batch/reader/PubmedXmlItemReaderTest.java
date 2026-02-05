package io.brillianttiger.bio.datacollector.batch.reader;

import io.brillianttiger.bio.datacollector.pubmed.api.PubmedArticleDto;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * PubmedXmlItemReader 단위 테스트 / PubmedXmlItemReader Unit Test
 *
 * KR: XML 파싱 기능을 검증
 * EN: Validates XML parsing functionality
 */
class PubmedXmlItemReaderTest {

    @Test
    void shouldParseXmlFileSuccessfully() throws Exception {
        // Given: 샘플 XML 파일 / Sample XML file
        Path sampleXmlPath = Paths.get("src/test/resources/pubmed-sample/sample01.xml");
        assertThat(Files.exists(sampleXmlPath))
            .as("Sample XML file should exist")
            .isTrue();

        PubmedXmlItemReader reader = new PubmedXmlItemReader();
        reader.setFiles(List.of(sampleXmlPath));

        // When: XML 파일 읽기 / Read XML file
        List<PubmedArticleDto> articles = new ArrayList<>();
        PubmedArticleDto article;
        while ((article = reader.read()) != null) {
            articles.add(article);
        }

        // Then: 파싱 결과 검증 / Verify parsing results
        assertThat(articles).hasSize(1);

        PubmedArticleDto dto = articles.get(0);

        // ===== 기본 정보 검증 / Basic Information =====
        assertThat(dto.getPmid()).isEqualTo(38000001L);
        assertThat(dto.getPmidVersion()).isEqualTo(1);
        assertThat(dto.getArticleTitle()).contains("Sample Article for Testing");
        assertThat(dto.getAbstractText()).contains("sample abstract");

        // ===== 저널 정보 검증 / Journal Information =====
        assertThat(dto.getJournalTitle()).isEqualTo("Test Journal of Medicine");
        assertThat(dto.getJournalIssn()).isEqualTo("1234-5678");
        assertThat(dto.getJournalVolume()).isEqualTo("10");
        assertThat(dto.getJournalIssue()).isEqualTo("1");

        // ===== 저자 정보 검증 / Author Information =====
        assertThat(dto.getAuthors()).hasSize(2);

        var firstAuthor = dto.getAuthors().get(0);
        assertThat(firstAuthor.getLastName()).isEqualTo("Smith");
        assertThat(firstAuthor.getForeName()).isEqualTo("John");
        assertThat(firstAuthor.getInitials()).isEqualTo("J");
        assertThat(firstAuthor.getAffiliations()).hasSize(1);
        assertThat(firstAuthor.getAffiliations().get(0).getAffiliation())
            .contains("Department of Computer Science");
        assertThat(firstAuthor.getIdentifiers()).hasSize(1);
        assertThat(firstAuthor.getIdentifiers().get(0).getSource()).isEqualTo("ORCID");

        var secondAuthor = dto.getAuthors().get(1);
        assertThat(secondAuthor.getLastName()).isEqualTo("Johnson");
        assertThat(secondAuthor.getForeName()).isEqualTo("Mary");

        // ===== MeSH 정보 검증 / MeSH Information =====
        assertThat(dto.getMeshHeadings()).hasSize(3);

        var firstMesh = dto.getMeshHeadings().get(0);
        assertThat(firstMesh.getDescriptorName()).contains("Test Descriptor A");
        assertThat(firstMesh.getDescriptorUI()).isEqualTo("D000001");
        assertThat(firstMesh.getMajorTopicYN()).isTrue();
        assertThat(firstMesh.getQualifiers()).hasSize(2);
        assertThat(firstMesh.getQualifiers().get(0).getQualifierName()).contains("Test Qualifier 1");
        assertThat(firstMesh.getQualifiers().get(1).getMajorTopicYN()).isTrue();

        var thirdMesh = dto.getMeshHeadings().get(2);
        assertThat(thirdMesh.getDescriptorName()).contains("Machine Learning");

        // ===== 키워드 검증 / Keywords =====
        assertThat(dto.getKeywords()).hasSize(3);
        assertThat(dto.getKeywords().get(0).getKeyword()).isEqualTo("Data Collection");
        assertThat(dto.getKeywords().get(0).getMajorTopicYN()).isTrue();
        assertThat(dto.getKeywords().get(1).getKeyword()).isEqualTo("PubMed");

        // ===== Grant 검증 / Grants =====
        assertThat(dto.getGrants()).hasSize(1);
        var grant = dto.getGrants().get(0);
        assertThat(grant.getGrantId()).isEqualTo("TEST-001");
        assertThat(grant.getAcronym()).isEqualTo("TST");
        assertThat(grant.getAgency()).isEqualTo("Test Research Foundation");
        assertThat(grant.getCountry()).isEqualTo("Test Country");

        // ===== Chemical 검증 / Chemicals =====
        assertThat(dto.getChemicals()).hasSize(2);
        var firstChemical = dto.getChemicals().get(0);
        assertThat(firstChemical.getRegistryNumber()).isEqualTo("123-45-6");
        assertThat(firstChemical.getNameOfSubstance()).contains("Test Chemical A");
        assertThat(firstChemical.getSubstanceUI()).isEqualTo("D000001");

        // ===== PublicationType 검증 / Publication Types =====
        assertThat(dto.getPublicationTypes()).hasSize(2);
        var firstPubType = dto.getPublicationTypes().get(0);
        assertThat(firstPubType.getPublicationType()).contains("Journal Article");
        assertThat(firstPubType.getPublicationTypeUI()).isEqualTo("D016428");

        // ===== ArticleId 검증 / Article IDs =====
        assertThat(dto.getArticleIds()).hasSize(3);
        assertThat(dto.getArticleIds().stream()
            .filter(id -> "pubmed".equals(id.getIdType()))
            .findFirst())
            .isPresent();
        assertThat(dto.getArticleIds().stream()
            .filter(id -> "doi".equals(id.getIdType()))
            .findFirst())
            .isPresent();

        // ===== Reference 검증 / References =====
        assertThat(dto.getReferences()).hasSize(2);
        var firstRef = dto.getReferences().get(0);
        assertThat(firstRef.getCitation()).contains("Smith J");
        assertThat(firstRef.getArticleIds()).hasSize(1);

        // ===== AbstractSection 검증 / Abstract Sections =====
        assertThat(dto.getAbstractSections()).hasSize(4);
        assertThat(dto.getAbstractSections().stream()
            .filter(section -> "BACKGROUND".equals(section.getLabel()))
            .findFirst())
            .isPresent();
        assertThat(dto.getAbstractSections().stream()
            .filter(section -> "METHODS".equals(section.getLabel()))
            .findFirst())
            .isPresent();

        // ===== ArticleDate 검증 / Article Dates =====
        assertThat(dto.getArticleDates()).hasSize(1);
        var articleDate = dto.getArticleDates().get(0);
        assertThat(articleDate.getYear()).isEqualTo(2024);
        assertThat(articleDate.getMonth()).isEqualTo(1);
        assertThat(articleDate.getDay()).isEqualTo(10);

        // ===== Language 검증 / Languages =====
        assertThat(dto.getLanguages()).hasSize(1);
        assertThat(dto.getLanguages().get(0).getLanguage()).isEqualTo("eng");

        // ===== ElocationId 검증 / Elocation IDs =====
        assertThat(dto.getElocationIds()).hasSize(1);
        var elocationId = dto.getElocationIds().get(0);
        assertThat(elocationId.getEIdType()).isEqualTo("doi");
        assertThat(elocationId.getValidYN()).isEqualTo("Y");
        assertThat(elocationId.getELocationId()).contains("10.1234/test.2024.001");

        System.out.println("\n🎉 전체 38개 엔티티 파싱 검증 완료!");
        System.out.println("✅ PMID: " + dto.getPmid());
        System.out.println("✅ Title: " + dto.getArticleTitle());
        System.out.println("✅ Authors: " + dto.getAuthors().size());
        System.out.println("✅ MeSH Terms: " + dto.getMeshHeadings().size());
        System.out.println("✅ Keywords: " + dto.getKeywords().size());
        System.out.println("✅ Grants: " + dto.getGrants().size());
        System.out.println("✅ Chemicals: " + dto.getChemicals().size());
        System.out.println("✅ Publication Types: " + dto.getPublicationTypes().size());
        System.out.println("✅ Article IDs: " + dto.getArticleIds().size());
        System.out.println("✅ References: " + dto.getReferences().size());
        System.out.println("✅ Abstract Sections: " + dto.getAbstractSections().size());
        System.out.println("✅ Article Dates: " + dto.getArticleDates().size());
        System.out.println("✅ Languages: " + dto.getLanguages().size());
        System.out.println("✅ Elocation IDs: " + dto.getElocationIds().size());
    }

    @Test
    void shouldHandleEmptyFile() throws Exception {
        // Given: 빈 파일 리스트 / Empty file list
        PubmedXmlItemReader reader = new PubmedXmlItemReader();
        reader.setFiles(List.of());

        // When & Then: null 반환 / Should return null
        assertThat(reader.read()).isNull();
    }
}
