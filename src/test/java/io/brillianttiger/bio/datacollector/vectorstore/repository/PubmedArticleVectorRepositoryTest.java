package io.brillianttiger.bio.datacollector.vectorstore.repository;

import io.brillianttiger.bio.datacollector.vectorstore.domain.PubmedArticleVector;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * PubmedArticleVectorRepository 테스트 / PubmedArticleVectorRepository Test
 *
 * Note: H2 데이터베이스는 PostgreSQL의 vector 타입을 지원하지 않으므로 실제 PostgreSQL 환경에서 테스트 필요
 * Note: H2 database doesn't support PostgreSQL vector type, requires actual PostgreSQL environment for testing
 */
@DataJpaTest
@ActiveProfiles("test")
@Disabled("H2 does not support PostgreSQL vector type - requires PostgreSQL for testing")
class PubmedArticleVectorRepositoryTest {

    @Autowired
    private PubmedArticleVectorRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndFindVector() {
        // Given: Vector 엔티티 생성 / Create vector entity
        float[] embedding = new float[1536];
        for (int i = 0; i < embedding.length; i++) {
            embedding[i] = (float) Math.random();
        }

        String[] meshTerms = {"Humans", "Cancer", "Treatment"};

        PubmedArticleVector vector = PubmedArticleVector.builder()
                .pmid(12345678L)
                .embedding(embedding)
                .meshTerms(meshTerms)
                .title("Test Article Title for Vector Search")
                .abstractText("This is a test abstract for vector embedding.")
                .pubYear(2024)
                .pubMonth(1)
                .journalTitle("Test Journal")
                .language("eng")
                .embeddingModel("openai-3-small")
                .embeddingCreatedAt(LocalDateTime.now())
                .build();

        // When: 저장 / Save
        PubmedArticleVector saved = repository.save(vector);
        entityManager.flush();
        entityManager.clear();

        // Then: 조회 확인 / Verify retrieval
        PubmedArticleVector found = repository.findById(saved.getId()).orElseThrow();

        assertThat(found.getPmid()).isEqualTo(12345678L);
        assertThat(found.getEmbedding()).hasSize(1536);
        assertThat(found.getMeshTerms()).containsExactly("Humans", "Cancer", "Treatment");
        assertThat(found.getTitle()).isEqualTo("Test Article Title for Vector Search");
        assertThat(found.getAbstractText()).isEqualTo("This is a test abstract for vector embedding.");
        assertThat(found.getPubYear()).isEqualTo(2024);
        assertThat(found.getPubMonth()).isEqualTo(1);
        assertThat(found.getJournalTitle()).isEqualTo("Test Journal");
        assertThat(found.getLanguage()).isEqualTo("eng");
        assertThat(found.getEmbeddingModel()).isEqualTo("openai-3-small");

        System.out.println("✅ Vector 저장 및 조회 테스트 통과!");
    }

    @Test
    void shouldFindByPmid() {
        // Given: Vector 저장 / Save vector
        float[] embedding = new float[1536];
        for (int i = 0; i < embedding.length; i++) {
            embedding[i] = 0.1f;
        }

        PubmedArticleVector vector = PubmedArticleVector.builder()
                .pmid(99999999L)
                .embedding(embedding)
                .meshTerms(new String[]{"Test"})
                .title("Find By PMID Test")
                .embeddingModel("test-model")
                .embeddingCreatedAt(LocalDateTime.now())
                .build();

        repository.save(vector);
        entityManager.flush();
        entityManager.clear();

        // When: PMID로 조회 / Find by PMID
        Optional<PubmedArticleVector> found = repository.findByPmid(99999999L);

        // Then: 결과 확인 / Verify results
        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Find By PMID Test");

        System.out.println("✅ PMID로 Vector 조회 테스트 통과!");
    }

    @Test
    void shouldCheckExistsByPmid() {
        // Given: Vector 저장 / Save vector
        float[] embedding = new float[1536];
        PubmedArticleVector vector = PubmedArticleVector.builder()
                .pmid(88888888L)
                .embedding(embedding)
                .meshTerms(new String[]{"Test"})
                .title("Existence Test")
                .embeddingModel("test-model")
                .embeddingCreatedAt(LocalDateTime.now())
                .build();

        repository.save(vector);
        entityManager.flush();

        // When & Then: 존재 여부 확인 / Check existence
        assertThat(repository.existsByPmid(88888888L)).isTrue();
        assertThat(repository.existsByPmid(11111111L)).isFalse();

        System.out.println("✅ Vector 존재 여부 확인 테스트 통과!");
    }

    @Test
    void shouldCountVectors() {
        // Given: 여러 Vector 저장 / Save multiple vectors
        for (int i = 1; i <= 3; i++) {
            float[] embedding = new float[1536];
            PubmedArticleVector vector = PubmedArticleVector.builder()
                    .pmid(20000000L + i)
                    .embedding(embedding)
                    .meshTerms(new String[]{"Test" + i})
                    .title("Count Test " + i)
                    .embeddingModel("test-model")
                    .embeddingCreatedAt(LocalDateTime.now())
                    .build();
            repository.save(vector);
        }
        entityManager.flush();

        // When & Then: 카운트 확인 / Verify count
        long count = repository.count();
        assertThat(count).isGreaterThanOrEqualTo(3);

        System.out.println("✅ Vector 카운트 테스트 통과! (총 " + count + "개)");
    }

    @Test
    void shouldDeleteVector() {
        // Given
        float[] embedding = new float[1536];
        PubmedArticleVector vector = PubmedArticleVector.builder()
                .pmid(77777777L)
                .embedding(embedding)
                .meshTerms(new String[]{"Delete"})
                .title("Delete Test")
                .embeddingModel("test-model")
                .embeddingCreatedAt(LocalDateTime.now())
                .build();
        PubmedArticleVector saved = repository.save(vector);
        entityManager.flush();

        assertThat(repository.existsById(saved.getId())).isTrue();

        // When: 삭제 / Delete
        repository.deleteById(saved.getId());
        entityManager.flush();

        // Then: 삭제 확인 / Verify deletion
        assertThat(repository.existsById(saved.getId())).isFalse();

        System.out.println("✅ Vector 삭제 테스트 통과!");
    }
}
