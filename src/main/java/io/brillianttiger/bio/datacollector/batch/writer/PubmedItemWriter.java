package io.brillianttiger.bio.datacollector.batch.writer;

import io.brillianttiger.bio.datacollector.pubmed.api.PubmedArticleDto;
import io.brillianttiger.bio.datacollector.pubmed.api.PubmedStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * PubMed Article Writer
 *
 * KR: PubMed Article을 데이터베이스에 저장하는 Writer
 * EN: Writer that saves PubMed articles to database
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PubmedItemWriter implements ItemWriter<PubmedArticleDto> {

    private final PubmedStorageService pubmedStorageService;

    @Override
    public void write(Chunk<? extends PubmedArticleDto> chunk) throws Exception {
        if (chunk.isEmpty()) {
            return;
        }

        log.info("Writing {} articles to database", chunk.size());

        try {
            List<PubmedArticleDto> articles = new ArrayList<>(chunk.getItems());
            pubmedStorageService.saveArticles(articles);
            log.info("Successfully saved {} articles", chunk.size());

        } catch (Exception e) {
            log.error("Failed to save articles", e);
            throw e;
        }
    }
}
