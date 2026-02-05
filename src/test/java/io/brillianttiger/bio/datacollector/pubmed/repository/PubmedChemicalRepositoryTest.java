package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedChemical;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * PubmedChemicalRepository 테스트 / PubmedChemicalRepository Test
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class PubmedChemicalRepositoryTest {

    @Autowired
    private PubmedChemicalRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndFindChemical() {
        // Given: Chemical 엔티티 생성 / Create chemical entity
        PubmedChemical chemical = PubmedChemical.builder()
                .pmid(12345678L)
                .registryNumber("50-99-7")
                .nameOfSubstance("Glucose")
                .ui("D005947")
                .chemicalOrder(1)
                .build();

        // When: 저장 / Save
        PubmedChemical saved = repository.save(chemical);
        entityManager.flush();
        entityManager.clear();

        // Then: 조회 확인 / Verify retrieval
        PubmedChemical found = repository.findById(saved.getId()).orElseThrow();

        assertThat(found.getPmid()).isEqualTo(12345678L);
        assertThat(found.getRegistryNumber()).isEqualTo("50-99-7");
        assertThat(found.getNameOfSubstance()).isEqualTo("Glucose");
        assertThat(found.getUi()).isEqualTo("D005947");
        assertThat(found.getChemicalOrder()).isEqualTo(1);

        System.out.println("✅ Chemical 저장 및 조회 테스트 통과!");
    }

    @Test
    void shouldSaveMultipleChemicals() {
        // Given: 여러 Chemical 저장 / Save multiple chemicals
        for (int i = 1; i <= 4; i++) {
            PubmedChemical chemical = PubmedChemical.builder()
                    .pmid(99999999L)
                    .registryNumber("REG-" + i)
                    .nameOfSubstance("Chemical" + i)
                    .ui("UI" + i)
                    .chemicalOrder(i)
                    .build();
            repository.save(chemical);
        }
        entityManager.flush();

        // When & Then: 카운트 확인 / Verify count
        long count = repository.count();
        assertThat(count).isGreaterThanOrEqualTo(4);

        System.out.println("✅ 여러 Chemical 저장 테스트 통과! (총 " + count + "개)");
    }

    @Test
    void shouldDeleteChemical() {
        // Given
        PubmedChemical chemical = PubmedChemical.builder()
                .pmid(88888888L)
                .registryNumber("DELETE-TEST")
                .nameOfSubstance("DeleteTest")
                .ui("D_TEST")
                .chemicalOrder(1)
                .build();
        PubmedChemical saved = repository.save(chemical);
        entityManager.flush();

        assertThat(repository.existsById(saved.getId())).isTrue();

        // When: 삭제 / Delete
        repository.deleteById(saved.getId());
        entityManager.flush();

        // Then: 삭제 확인 / Verify deletion
        assertThat(repository.existsById(saved.getId())).isFalse();

        System.out.println("✅ Chemical 삭제 테스트 통과!");
    }
}
