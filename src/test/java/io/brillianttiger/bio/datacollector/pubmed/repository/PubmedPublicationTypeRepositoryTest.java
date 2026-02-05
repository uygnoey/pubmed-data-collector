package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedPublicationType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * PubmedPublicationTypeRepository 테스트 / PubmedPublicationTypeRepository Test
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class PubmedPublicationTypeRepositoryTest {

    @Autowired
    private PubmedPublicationTypeRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndFindPublicationType() {
        // Given: PublicationType 엔티티 생성 / Create publication type entity
        PubmedPublicationType pubType = PubmedPublicationType.builder()
                .pmid(12345678L)
                .publicationType("Journal Article")
                .ui("D016428")
                .pubTypeOrder(1)
                .build();

        // When: 저장 / Save
        PubmedPublicationType saved = repository.save(pubType);
        entityManager.flush();
        entityManager.clear();

        // Then: 조회 확인 / Verify retrieval
        PubmedPublicationType found = repository.findById(saved.getId()).orElseThrow();

        assertThat(found.getPmid()).isEqualTo(12345678L);
        assertThat(found.getPublicationType()).isEqualTo("Journal Article");
        assertThat(found.getUi()).isEqualTo("D016428");
        assertThat(found.getPubTypeOrder()).isEqualTo(1);

        System.out.println("✅ PublicationType 저장 및 조회 테스트 통과!");
    }

    @Test
    void shouldSaveMultiplePublicationTypes() {
        // Given: 여러 PublicationType 저장 / Save multiple publication types
        String[] types = {"Journal Article", "Research Support", "Review", "Clinical Trial"};
        for (int i = 0; i < types.length; i++) {
            PubmedPublicationType pubType = PubmedPublicationType.builder()
                    .pmid(99999999L)
                    .publicationType(types[i])
                    .ui("D" + (i + 1))
                    .pubTypeOrder(i + 1)
                    .build();
            repository.save(pubType);
        }
        entityManager.flush();

        // When & Then: 카운트 확인 / Verify count
        long count = repository.count();
        assertThat(count).isGreaterThanOrEqualTo(4);

        System.out.println("✅ 여러 PublicationType 저장 테스트 통과! (총 " + count + "개)");
    }

    @Test
    void shouldDeletePublicationType() {
        // Given
        PubmedPublicationType pubType = PubmedPublicationType.builder()
                .pmid(88888888L)
                .publicationType("DeleteTest")
                .ui("D_DELETE")
                .pubTypeOrder(1)
                .build();
        PubmedPublicationType saved = repository.save(pubType);
        entityManager.flush();

        assertThat(repository.existsById(saved.getId())).isTrue();

        // When: 삭제 / Delete
        repository.deleteById(saved.getId());
        entityManager.flush();

        // Then: 삭제 확인 / Verify deletion
        assertThat(repository.existsById(saved.getId())).isFalse();

        System.out.println("✅ PublicationType 삭제 테스트 통과!");
    }
}
