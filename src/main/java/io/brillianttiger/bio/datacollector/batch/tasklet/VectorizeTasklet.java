package io.brillianttiger.bio.datacollector.batch.tasklet;

import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedArticle;
import io.brillianttiger.bio.datacollector.pubmed.domain.PubmedMeshHeading;
import io.brillianttiger.bio.datacollector.pubmed.repository.PubmedArticleRepository;
import io.brillianttiger.bio.datacollector.pubmed.repository.PubmedMeshHeadingRepository;
import io.brillianttiger.bio.datacollector.vectorstore.api.EmbeddingService;
import io.brillianttiger.bio.datacollector.vectorstore.domain.PubmedArticleVector;
import io.brillianttiger.bio.datacollector.vectorstore.repository.PubmedArticleVectorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 논문 벡터화 Tasklet / Article Vectorization Tasklet
 *
 * KR: PostgreSQL에 저장된 논문을 읽어 임베딩 생성 후 벡터 DB에 저장
 * EN: Read articles from PostgreSQL, generate embeddings, and store in vector DB
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VectorizeTasklet implements Tasklet {

    private final PubmedArticleRepository articleRepository;
    private final PubmedMeshHeadingRepository meshHeadingRepository;
    private final PubmedArticleVectorRepository vectorRepository;
    private final EmbeddingService embeddingService;

    @Value("${vectorstore.embedding.batch-size:100}")
    private int batchSize;

    @Override
    @Transactional
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        log.info("Starting vectorization process with batch size: {}", batchSize);

        long startTime = System.currentTimeMillis();
        int totalProcessed = 0;
        int totalVectorized = 0;

        // 벡터화되지 않은 논문 조회 / Find articles not yet vectorized
        List<PubmedArticle> articles = findArticlesNotVectorized();
        log.info("Found {} articles to vectorize", articles.size());

        if (articles.isEmpty()) {
            log.info("No articles to vectorize");
            return RepeatStatus.FINISHED;
        }

        // 배치 단위로 처리 / Process in batches
        for (int i = 0; i < articles.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, articles.size());
            List<PubmedArticle> batch = articles.subList(i, endIndex);

            try {
                int vectorized = processBatch(batch);
                totalProcessed += batch.size();
                totalVectorized += vectorized;

                log.info("Processed batch {}/{}: {} articles vectorized",
                        (i / batchSize) + 1,
                        (articles.size() + batchSize - 1) / batchSize,
                        vectorized);

            } catch (Exception e) {
                log.error("Failed to process batch starting at index {}", i, e);
                // Continue with next batch
            }
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("Vectorization completed: {} articles processed, {} vectorized in {}ms",
                totalProcessed, totalVectorized, duration);

        contribution.incrementWriteCount(totalVectorized);
        return RepeatStatus.FINISHED;
    }

    /**
     * 벡터화되지 않은 논문 조회 / Find articles not vectorized
     *
     * @return 논문 목록 / List of articles
     */
    private List<PubmedArticle> findArticlesNotVectorized() {
        // 모든 논문 조회
        List<PubmedArticle> allArticles = articleRepository.findAll();

        // 이미 벡터화된 PMID 조회
        List<Long> vectorizedPmids = vectorRepository.findAll().stream()
                .map(PubmedArticleVector::getPmid)
                .collect(Collectors.toList());

        // 벡터화되지 않은 논문 필터링
        return allArticles.stream()
                .filter(article -> !vectorizedPmids.contains(article.getPmid()))
                .collect(Collectors.toList());
    }

    /**
     * 배치 처리 / Process batch
     *
     * @param articles 논문 목록 / List of articles
     * @return 벡터화된 개수 / Number of vectorized articles
     */
    private int processBatch(List<PubmedArticle> articles) {
        List<String> texts = new ArrayList<>();
        List<PubmedArticleVector> vectors = new ArrayList<>();

        // 1. 텍스트 추출 / Extract texts
        for (PubmedArticle article : articles) {
            try {
                String text = extractEmbeddingText(article);
                texts.add(text);
            } catch (Exception e) {
                log.error("Failed to extract text for PMID: {}", article.getPmid(), e);
                texts.add(""); // 빈 텍스트 추가
            }
        }

        // 2. 배치 임베딩 생성 / Generate batch embeddings
        List<float[]> embeddings;
        try {
            embeddings = embeddingService.embedBatch(texts);
        } catch (Exception e) {
            log.error("Failed to generate batch embeddings", e);
            return 0;
        }

        // 3. 벡터 엔티티 생성 / Create vector entities
        for (int i = 0; i < articles.size(); i++) {
            PubmedArticle article = articles.get(i);
            float[] embedding = embeddings.get(i);

            try {
                PubmedArticleVector vector = createVectorEntity(article, embedding);
                vectors.add(vector);
            } catch (Exception e) {
                log.error("Failed to create vector entity for PMID: {}", article.getPmid(), e);
            }
        }

        // 4. 벡터 저장 / Save vectors
        if (!vectors.isEmpty()) {
            vectorRepository.saveAll(vectors);
            log.debug("Saved {} vectors to database", vectors.size());
        }

        return vectors.size();
    }

    /**
     * 임베딩용 텍스트 추출 / Extract text for embedding
     *
     * KR: Title + Abstract + MeSH Terms 결합
     * EN: Combine title, abstract, and MeSH terms
     *
     * @param article 논문 / Article
     * @return 임베딩용 텍스트 / Text for embedding
     */
    private String extractEmbeddingText(PubmedArticle article) {
        StringBuilder text = new StringBuilder();

        // Title
        if (article.getArticleTitle() != null) {
            text.append("Title: ").append(article.getArticleTitle()).append("\n\n");
        }

        // Abstract
        if (article.getAbstractText() != null && !article.getAbstractText().isEmpty()) {
            text.append("Abstract: ").append(article.getAbstractText()).append("\n\n");
        }

        // MeSH Terms
        List<String> meshTerms = extractMeshTerms(article.getPmid());
        if (!meshTerms.isEmpty()) {
            text.append("MeSH Terms: ").append(String.join(", ", meshTerms));
        }

        return text.toString();
    }

    /**
     * MeSH Terms 추출 / Extract MeSH terms
     *
     * @param pmid PubMed ID
     * @return MeSH 용어 목록 / List of MeSH terms
     */
    private List<String> extractMeshTerms(Long pmid) {
        List<PubmedMeshHeading> meshHeadings = meshHeadingRepository.findByPmid(pmid);

        return meshHeadings.stream()
                .map(PubmedMeshHeading::getDescriptorName)
                .filter(name -> name != null && !name.isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 벡터 엔티티 생성 / Create vector entity
     *
     * @param article 논문 / Article
     * @param embedding 임베딩 벡터 / Embedding vector
     * @return 벡터 엔티티 / Vector entity
     */
    private PubmedArticleVector createVectorEntity(PubmedArticle article, float[] embedding) {
        List<String> meshTerms = extractMeshTerms(article.getPmid());

        return PubmedArticleVector.builder()
                .pmid(article.getPmid())
                .embedding(embedding)
                .meshTerms(meshTerms.toArray(new String[0]))
                .title(article.getArticleTitle())
                .abstractText(article.getAbstractText())
                .pubYear(article.getJournalPubYear())
                .pubMonth(article.getJournalPubMonth())
                .journalTitle(article.getJournalTitle())
                .language(article.getPrimaryLanguage())
                .embeddingModel(embeddingService.getModelName())
                .embeddingCreatedAt(LocalDateTime.now())
                .build();
    }
}
