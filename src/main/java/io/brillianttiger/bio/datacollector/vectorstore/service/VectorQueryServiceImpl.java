package io.brillianttiger.bio.datacollector.vectorstore.service;

import io.brillianttiger.bio.datacollector.vectorstore.api.VectorQueryService;
import io.brillianttiger.bio.datacollector.vectorstore.domain.PubmedArticleVector;
import io.brillianttiger.bio.datacollector.vectorstore.repository.PubmedArticleVectorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 벡터 조회 서비스 구현 / Vector Query Service Implementation
 *
 * KR: 논문 벡터 데이터 조회 서비스 구현체
 * EN: Implementation of vector query service
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VectorQueryServiceImpl implements VectorQueryService {

    private final PubmedArticleVectorRepository vectorRepository;

    @Override
    public boolean existsByPmid(Long pmid) {
        log.debug("Checking if vector exists: PMID={}", pmid);
        return vectorRepository.existsByPmid(pmid);
    }

    @Override
    public long count() {
        log.debug("Counting total vectors");
        return vectorRepository.count();
    }

    @Override
    public Optional<PubmedArticleVector> findByPmid(Long pmid) {
        log.debug("Finding vector by PMID: {}", pmid);
        return vectorRepository.findByPmid(pmid);
    }

    @Override
    public List<PubmedArticleVector> findAll() {
        log.debug("Finding all vectors");
        return vectorRepository.findAll();
    }
}
