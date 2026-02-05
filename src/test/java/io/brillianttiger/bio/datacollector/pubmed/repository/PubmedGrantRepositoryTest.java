package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedGrant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * PubmedGrantRepository 테스트 / PubmedGrantRepository Test
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class PubmedGrantRepositoryTest {

    @Autowired
    private PubmedGrantRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndFindGrant() {
        // Given: Grant 엔티티 생성 / Create grant entity
        PubmedGrant grant = PubmedGrant.builder()
                .pmid(12345678L)
                .grantId("R01CA123456")
                .acronym("NCI")
                .agency("National Cancer Institute")
                .country("United States")
                .grantOrder(1)
                .build();

        // When: 저장 / Save
        PubmedGrant saved = repository.save(grant);
        entityManager.flush();
        entityManager.clear();

        // Then: 조회 확인 / Verify retrieval
        PubmedGrant found = repository.findById(saved.getId()).orElseThrow();

        assertThat(found.getPmid()).isEqualTo(12345678L);
        assertThat(found.getGrantId()).isEqualTo("R01CA123456");
        assertThat(found.getAcronym()).isEqualTo("NCI");
        assertThat(found.getAgency()).isEqualTo("National Cancer Institute");
        assertThat(found.getCountry()).isEqualTo("United States");
        assertThat(found.getGrantOrder()).isEqualTo(1);

        System.out.println("✅ Grant 저장 및 조회 테스트 통과!");
    }

    @Test
    void shouldSaveMultipleGrants() {
        // Given: 여러 Grant 저장 / Save multiple grants
        for (int i = 1; i <= 3; i++) {
            PubmedGrant grant = PubmedGrant.builder()
                    .pmid(99999999L)
                    .grantId("GRANT" + i)
                    .agency("Agency" + i)
                    .grantOrder(i)
                    .build();
            repository.save(grant);
        }
        entityManager.flush();

        // When & Then: 카운트 확인 / Verify count
        long count = repository.count();
        assertThat(count).isGreaterThanOrEqualTo(3);

        System.out.println("✅ 여러 Grant 저장 테스트 통과! (총 " + count + "개)");
    }

    @Test
    void shouldDeleteGrant() {
        // Given
        PubmedGrant grant = PubmedGrant.builder()
                .pmid(88888888L)
                .grantId("DELETE_TEST")
                .grantOrder(1)
                .build();
        PubmedGrant saved = repository.save(grant);
        entityManager.flush();

        assertThat(repository.existsById(saved.getId())).isTrue();

        // When: 삭제 / Delete
        repository.deleteById(saved.getId());
        entityManager.flush();

        // Then: 삭제 확인 / Verify deletion
        assertThat(repository.existsById(saved.getId())).isFalse();

        System.out.println("✅ Grant 삭제 테스트 통과!");
    }
}
