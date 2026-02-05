package io.brillianttiger.bio.datacollector.pubmed.repository;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedKeyword;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * PubmedKeywordRepository 테스트 / PubmedKeywordRepository Test
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class PubmedKeywordRepositoryTest {

    @Autowired
    private PubmedKeywordRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndFindKeyword() {
        // Given: 키워드 엔티티 생성 / Create keyword entity
        PubmedKeyword keyword = PubmedKeyword.builder()
                .pmid(12345678L)
                .keyword("Machine Learning")
                .majorTopicYn(true)
                .owner("NOTNLM")
                .keywordOrder(1)
                .build();

        // When: 저장 / Save
        PubmedKeyword saved = repository.save(keyword);
        entityManager.flush();
        entityManager.clear();

        // Then: 조회 확인 / Verify retrieval
        PubmedKeyword found = repository.findById(saved.getId()).orElseThrow();

        assertThat(found.getPmid()).isEqualTo(12345678L);
        assertThat(found.getKeyword()).isEqualTo("Machine Learning");
        assertThat(found.getMajorTopicYn()).isTrue();
        assertThat(found.getOwner()).isEqualTo("NOTNLM");
        assertThat(found.getKeywordOrder()).isEqualTo(1);

        System.out.println("✅ Keyword 저장 및 조회 테스트 통과!");
    }

    @Test
    void shouldSaveMultipleKeywords() {
        // Given: 여러 키워드 저장 / Save multiple keywords
        for (int i = 1; i <= 5; i++) {
            PubmedKeyword keyword = PubmedKeyword.builder()
                    .pmid(99999999L)
                    .keyword("Keyword" + i)
                    .majorTopicYn(i == 1)
                    .keywordOrder(i)
                    .build();
            repository.save(keyword);
        }
        entityManager.flush();

        // When & Then: 카운트 확인 / Verify count
        long count = repository.count();
        assertThat(count).isGreaterThanOrEqualTo(5);

        System.out.println("✅ 여러 키워드 저장 테스트 통과! (총 " + count + "개)");
    }

    @Test
    void shouldDeleteKeyword() {
        // Given
        PubmedKeyword keyword = PubmedKeyword.builder()
                .pmid(88888888L)
                .keyword("DeleteTest")
                .keywordOrder(1)
                .build();
        PubmedKeyword saved = repository.save(keyword);
        entityManager.flush();

        assertThat(repository.existsById(saved.getId())).isTrue();

        // When: 삭제 / Delete
        repository.deleteById(saved.getId());
        entityManager.flush();

        // Then: 삭제 확인 / Verify deletion
        assertThat(repository.existsById(saved.getId())).isFalse();

        System.out.println("✅ Keyword 삭제 테스트 통과!");
    }
}
