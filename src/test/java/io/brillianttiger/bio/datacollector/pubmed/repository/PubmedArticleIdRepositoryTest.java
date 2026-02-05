package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticleId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * PubmedArticleIdRepository 테스트 / PubmedArticleIdRepository Test
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class PubmedArticleIdRepositoryTest {

    @Autowired
    private PubmedArticleIdRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndFindArticleId() {
        // Given: ArticleId 엔티티 생성 / Create article ID entity
        PubmedArticleId articleId = PubmedArticleId.builder()
                .pmid(12345678L)
                .idType("doi")
                .articleId("10.1038/nature12345")
                .build();

        // When: 저장 / Save
        PubmedArticleId saved = repository.save(articleId);
        entityManager.flush();
        entityManager.clear();

        // Then: 조회 확인 / Verify retrieval
        PubmedArticleId found = repository.findById(saved.getId()).orElseThrow();

        assertThat(found.getPmid()).isEqualTo(12345678L);
        assertThat(found.getIdType()).isEqualTo("doi");
        assertThat(found.getArticleId()).isEqualTo("10.1038/nature12345");

        System.out.println("✅ ArticleId 저장 및 조회 테스트 통과!");
    }

    @Test
    void shouldSaveMultipleArticleIds() {
        // Given: 여러 ArticleId 저장 (DOI, PMC, PII) / Save multiple article IDs
        String[][] idData = {
                {"doi", "10.1038/nature12345"},
                {"pmc", "PMC1234567"},
                {"pii", "S0140-6736(20)30567-5"}
        };

        for (String[] data : idData) {
            PubmedArticleId articleId = PubmedArticleId.builder()
                    .pmid(99999999L)
                    .idType(data[0])
                    .articleId(data[1])
                    .build();
            repository.save(articleId);
        }
        entityManager.flush();

        // When & Then: 카운트 확인 / Verify count
        long count = repository.count();
        assertThat(count).isGreaterThanOrEqualTo(3);

        System.out.println("✅ 여러 ArticleId 저장 테스트 통과! (총 " + count + "개)");
    }

    @Test
    void shouldDeleteArticleId() {
        // Given
        PubmedArticleId articleId = PubmedArticleId.builder()
                .pmid(88888888L)
                .idType("test")
                .articleId("DELETE_TEST_ID")
                .build();
        PubmedArticleId saved = repository.save(articleId);
        entityManager.flush();

        assertThat(repository.existsById(saved.getId())).isTrue();

        // When: 삭제 / Delete
        repository.deleteById(saved.getId());
        entityManager.flush();

        // Then: 삭제 확인 / Verify deletion
        assertThat(repository.existsById(saved.getId())).isFalse();

        System.out.println("✅ ArticleId 삭제 테스트 통과!");
    }
}
