package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedReference;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * PubmedReferenceRepository 테스트 / PubmedReferenceRepository Test
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class PubmedReferenceRepositoryTest {

    @Autowired
    private PubmedReferenceRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndFindReference() {
        // Given: Reference 엔티티 생성 / Create reference entity
        PubmedReference reference = PubmedReference.builder()
                .pmid(12345678L)
                .citation("Smith J, et al. Nature. 2020;123(4):456-789.")
                .referenceOrder(1)
                .build();

        // When: 저장 / Save
        PubmedReference saved = repository.save(reference);
        entityManager.flush();
        entityManager.clear();

        // Then: 조회 확인 / Verify retrieval
        PubmedReference found = repository.findById(saved.getId()).orElseThrow();

        assertThat(found.getPmid()).isEqualTo(12345678L);
        assertThat(found.getCitation()).isEqualTo("Smith J, et al. Nature. 2020;123(4):456-789.");
        assertThat(found.getReferenceOrder()).isEqualTo(1);

        System.out.println("✅ Reference 저장 및 조회 테스트 통과!");
    }

    @Test
    void shouldSaveMultipleReferences() {
        // Given: 여러 Reference 저장 / Save multiple references
        for (int i = 1; i <= 5; i++) {
            PubmedReference reference = PubmedReference.builder()
                    .pmid(99999999L)
                    .citation("Reference " + i + " citation text")
                    .referenceOrder(i)
                    .build();
            repository.save(reference);
        }
        entityManager.flush();

        // When & Then: 카운트 확인 / Verify count
        long count = repository.count();
        assertThat(count).isGreaterThanOrEqualTo(5);

        System.out.println("✅ 여러 Reference 저장 테스트 통과! (총 " + count + "개)");
    }

    @Test
    void shouldDeleteReference() {
        // Given
        PubmedReference reference = PubmedReference.builder()
                .pmid(88888888L)
                .citation("Delete test reference citation")
                .referenceOrder(1)
                .build();
        PubmedReference saved = repository.save(reference);
        entityManager.flush();

        assertThat(repository.existsById(saved.getId())).isTrue();

        // When: 삭제 / Delete
        repository.deleteById(saved.getId());
        entityManager.flush();

        // Then: 삭제 확인 / Verify deletion
        assertThat(repository.existsById(saved.getId())).isFalse();

        System.out.println("✅ Reference 삭제 테스트 통과!");
    }
}
