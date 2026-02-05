package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedMeshHeading;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * PubmedMeshHeadingRepository 테스트 / PubmedMeshHeadingRepository Test
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class PubmedMeshHeadingRepositoryTest {

    @Autowired
    private PubmedMeshHeadingRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndFindMeshHeading() {
        // Given: MeSH Heading 엔티티 생성 / Create MeSH heading entity
        PubmedMeshHeading mesh = PubmedMeshHeading.builder()
                .pmid(12345678L)
                .descriptorName("Humans")
                .descriptorUi("D006801")
                .descriptorMajorYn(true)
                .descriptorAutoHm(false)
                .descriptorType("Topic")
                .meshOrder(1)
                .build();

        // When: 저장 / Save
        PubmedMeshHeading saved = repository.save(mesh);
        entityManager.flush();
        entityManager.clear();

        // Then: 조회 확인 / Verify retrieval
        PubmedMeshHeading found = repository.findById(saved.getId()).orElseThrow();

        assertThat(found.getPmid()).isEqualTo(12345678L);
        assertThat(found.getDescriptorName()).isEqualTo("Humans");
        assertThat(found.getDescriptorUi()).isEqualTo("D006801");
        assertThat(found.getDescriptorMajorYn()).isTrue();
        assertThat(found.getDescriptorAutoHm()).isFalse();
        assertThat(found.getDescriptorType()).isEqualTo("Topic");
        assertThat(found.getMeshOrder()).isEqualTo(1);

        System.out.println("✅ MeSH Heading 저장 및 조회 테스트 통과!");
    }

    @Test
    void shouldFindByPmid() {
        // Given: 동일 PMID에 여러 MeSH Heading 저장 / Save multiple MeSH headings for same PMID
        Long testPmid = 99999999L;
        for (int i = 1; i <= 3; i++) {
            PubmedMeshHeading mesh = PubmedMeshHeading.builder()
                    .pmid(testPmid)
                    .descriptorName("MeshTerm" + i)
                    .descriptorUi("D00000" + i)
                    .descriptorMajorYn(i == 1)
                    .meshOrder(i)
                    .build();
            repository.save(mesh);
        }
        entityManager.flush();
        entityManager.clear();

        // When: PMID로 조회 / Find by PMID
        List<PubmedMeshHeading> found = repository.findByPmid(testPmid);

        // Then: 결과 확인 / Verify results
        assertThat(found).hasSize(3);
        assertThat(found.get(0).getDescriptorName()).isEqualTo("MeshTerm1");
        assertThat(found.get(1).getDescriptorName()).isEqualTo("MeshTerm2");
        assertThat(found.get(2).getDescriptorName()).isEqualTo("MeshTerm3");

        System.out.println("✅ PMID로 MeSH Heading 조회 테스트 통과! (총 " + found.size() + "개)");
    }

    @Test
    void shouldCountMeshHeadings() {
        // Given: 여러 MeSH Heading 저장 / Save multiple MeSH headings
        for (int i = 1; i <= 5; i++) {
            repository.save(PubmedMeshHeading.builder()
                    .pmid(20000000L + i)
                    .descriptorName("Term" + i)
                    .descriptorUi("D" + i)
                    .meshOrder(1)
                    .build());
        }
        entityManager.flush();

        // When & Then
        long count = repository.count();
        assertThat(count).isGreaterThanOrEqualTo(5);

        System.out.println("✅ MeSH Heading 카운트 테스트 통과! (총 " + count + "개)");
    }
}
