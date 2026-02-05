package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedAuthor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * PubmedAuthorRepository 테스트 / PubmedAuthorRepository Test
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class PubmedAuthorRepositoryTest {

    @Autowired
    private PubmedAuthorRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndFindAuthor() {
        // Given: 저자 엔티티 생성 / Create author entity
        PubmedAuthor author = PubmedAuthor.builder()
                .pmid(12345678L)
                .lastName("Kim")
                .foreName("Yeongyu")
                .firstName("Yeongyu")
                .middleName("Y")
                .initials("YY")
                .suffix("Jr")
                .collectiveName("Test Research Group")
                .validYn(true)
                .equalContrib(false)
                .authorOrder(1)
                .build();

        // When: 저장 / Save
        PubmedAuthor saved = repository.save(author);
        entityManager.flush();
        entityManager.clear();

        // Then: 조회 확인 / Verify retrieval
        PubmedAuthor found = repository.findById(saved.getId()).orElseThrow();

        assertThat(found.getPmid()).isEqualTo(12345678L);
        assertThat(found.getLastName()).isEqualTo("Kim");
        assertThat(found.getForeName()).isEqualTo("Yeongyu");
        assertThat(found.getFirstName()).isEqualTo("Yeongyu");
        assertThat(found.getMiddleName()).isEqualTo("Y");
        assertThat(found.getInitials()).isEqualTo("YY");
        assertThat(found.getSuffix()).isEqualTo("Jr");
        assertThat(found.getCollectiveName()).isEqualTo("Test Research Group");
        assertThat(found.getValidYn()).isTrue();
        assertThat(found.getEqualContrib()).isFalse();
        assertThat(found.getAuthorOrder()).isEqualTo(1);

        System.out.println("✅ Author 저장 및 조회 테스트 통과!");
    }

    @Test
    void shouldSaveMultipleAuthors() {
        // Given: 동일 PMID에 여러 저자 저장 / Save multiple authors for same PMID
        for (int i = 1; i <= 3; i++) {
            PubmedAuthor author = PubmedAuthor.builder()
                    .pmid(99999999L)
                    .lastName("Author" + i)
                    .foreName("Test" + i)
                    .authorOrder(i)
                    .build();
            repository.save(author);
        }
        entityManager.flush();

        // When & Then: 카운트 확인 / Verify count
        long count = repository.count();
        assertThat(count).isGreaterThanOrEqualTo(3);

        System.out.println("✅ 여러 저자 저장 테스트 통과! (총 " + count + "명)");
    }

    @Test
    void shouldDeleteAuthor() {
        // Given
        PubmedAuthor author = PubmedAuthor.builder()
                .pmid(88888888L)
                .lastName("DeleteTest")
                .foreName("Test")
                .authorOrder(1)
                .build();
        PubmedAuthor saved = repository.save(author);
        entityManager.flush();

        assertThat(repository.existsById(saved.getId())).isTrue();

        // When: 삭제 / Delete
        repository.deleteById(saved.getId());
        entityManager.flush();

        // Then: 삭제 확인 / Verify deletion
        assertThat(repository.existsById(saved.getId())).isFalse();

        System.out.println("✅ Author 삭제 테스트 통과!");
    }
}
