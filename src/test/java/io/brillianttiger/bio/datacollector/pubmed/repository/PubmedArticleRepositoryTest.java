package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticle;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * PubmedArticleRepository 테스트 / PubmedArticleRepository Test
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class PubmedArticleRepositoryTest {

    @Autowired
    private PubmedArticleRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndFindArticle() {
        // Given: 논문 엔티티 생성 / Create article entity
        PubmedArticle article = PubmedArticle.builder()
                .pmid(12345678L)
                .pmidVersion(1)
                .citationStatus("MEDLINE")
                .pubModel("Print")
                .articleTitle("Test Article Title")
                .abstractText("Test abstract text for the article.")
                .journalTitle("Test Journal")
                .journalIssn("1234-5678")
                .journalVolume("10")
                .journalIssue("5")
                .primaryLanguage("eng")
                .dateCompleted(LocalDate.of(2024, 1, 15))
                .build();

        // When: 저장 / Save
        PubmedArticle saved = repository.save(article);
        entityManager.flush();
        entityManager.clear();

        // Then: 조회 확인 / Verify retrieval
        PubmedArticle found = repository.findById(12345678L).orElseThrow();

        assertThat(found.getPmid()).isEqualTo(12345678L);
        assertThat(found.getArticleTitle()).isEqualTo("Test Article Title");
        assertThat(found.getAbstractText()).contains("Test abstract");
        assertThat(found.getJournalTitle()).isEqualTo("Test Journal");
        assertThat(found.getPrimaryLanguage()).isEqualTo("eng");
        assertThat(found.getDateCompleted()).isEqualTo(LocalDate.of(2024, 1, 15));

        System.out.println("✅ Article 저장 및 조회 테스트 통과!");
    }

    @Test
    void shouldFindAllArticlesWithPagination() {
        // Given: 여러 논문 저장 / Save multiple articles
        for (int i = 1; i <= 15; i++) {
            PubmedArticle article = PubmedArticle.builder()
                    .pmid(10000000L + i)
                    .citationStatus("MEDLINE")
                    .pubModel("Print")
                    .articleTitle("Article " + i)
                    .abstractText("Abstract " + i)
                    .build();
            repository.save(article);
        }
        entityManager.flush();

        // When: 페이징 조회 / Query with pagination
        Page<PubmedArticle> page1 = repository.findAll(PageRequest.of(0, 10));
        Page<PubmedArticle> page2 = repository.findAll(PageRequest.of(1, 10));

        // Then: 페이징 검증 / Verify pagination
        assertThat(page1.getTotalElements()).isEqualTo(15);
        assertThat(page1.getTotalPages()).isEqualTo(2);
        assertThat(page1.getContent()).hasSize(10);
        assertThat(page2.getContent()).hasSize(5);

        System.out.println("✅ 페이징 조회 테스트 통과!");
        System.out.println("   - 총 논문 수: " + page1.getTotalElements());
        System.out.println("   - 페이지 1 크기: " + page1.getContent().size());
        System.out.println("   - 페이지 2 크기: " + page2.getContent().size());
    }

    @Test
    void shouldCheckExistence() {
        // Given
        PubmedArticle article = PubmedArticle.builder()
                .pmid(99999999L)
                .citationStatus("MEDLINE")
                .pubModel("Print")
                .articleTitle("Existence Test")
                .build();
        repository.save(article);
        entityManager.flush();

        // When & Then
        assertThat(repository.existsById(99999999L)).isTrue();
        assertThat(repository.existsById(11111111L)).isFalse();

        System.out.println("✅ 존재 여부 확인 테스트 통과!");
    }

    @Test
    void shouldCountArticles() {
        // Given: 5개 논문 저장 / Save 5 articles
        for (int i = 1; i <= 5; i++) {
            repository.save(PubmedArticle.builder()
                    .pmid(20000000L + i)
                    .citationStatus("MEDLINE")
                    .pubModel("Print")
                    .articleTitle("Count Test " + i)
                    .build());
        }
        entityManager.flush();

        // When & Then
        long count = repository.count();
        assertThat(count).isGreaterThanOrEqualTo(5);

        System.out.println("✅ 카운트 테스트 통과! (총 " + count + "개)");
    }

    @Test
    void shouldDeleteArticle() {
        // Given
        PubmedArticle article = PubmedArticle.builder()
                .pmid(88888888L)
                .citationStatus("MEDLINE")
                .pubModel("Print")
                .articleTitle("Delete Test")
                .build();
        repository.save(article);
        entityManager.flush();

        assertThat(repository.existsById(88888888L)).isTrue();

        // When: 삭제 / Delete
        repository.deleteById(88888888L);
        entityManager.flush();

        // Then: 삭제 확인 / Verify deletion
        assertThat(repository.existsById(88888888L)).isFalse();

        System.out.println("✅ 삭제 테스트 통과!");
    }

    @Test
    void shouldUpdateArticle() {
        // Given: 초기 저장 / Initial save
        PubmedArticle article = PubmedArticle.builder()
                .pmid(77777777L)
                .citationStatus("MEDLINE")
                .pubModel("Print")
                .articleTitle("Original Title")
                .abstractText("Original Abstract")
                .build();
        repository.save(article);
        entityManager.flush();
        entityManager.clear();

        // When: 업데이트 / Update
        PubmedArticle found = repository.findById(77777777L).orElseThrow();
        found = PubmedArticle.builder()
                .pmid(found.getPmid())
                .citationStatus("MEDLINE")
                .pubModel("Electronic")
                .articleTitle("Updated Title")
                .abstractText("Updated Abstract")
                .journalTitle("New Journal")
                .build();
        repository.save(found);
        entityManager.flush();
        entityManager.clear();

        // Then: 업데이트 확인 / Verify update
        PubmedArticle updated = repository.findById(77777777L).orElseThrow();
        assertThat(updated.getArticleTitle()).isEqualTo("Updated Title");
        assertThat(updated.getAbstractText()).isEqualTo("Updated Abstract");
        assertThat(updated.getJournalTitle()).isEqualTo("New Journal");

        System.out.println("✅ 업데이트 테스트 통과!");
    }
}
