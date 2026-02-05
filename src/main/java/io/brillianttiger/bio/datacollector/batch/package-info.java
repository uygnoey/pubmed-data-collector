/**
 * 배치 처리 모듈 / Batch processing module
 *
 * KR: Spring Batch 기반 PubMed 데이터 수집 및 처리를 위한 모듈
 * EN: Module for Spring Batch-based PubMed data collection and processing
 */
@org.springframework.modulith.ApplicationModule(
    displayName = "Batch Processing",
    allowedDependencies = {"pubmed", "ftp", "vectorstore"}
)
package io.brillianttiger.bio.datacollector.batch;
