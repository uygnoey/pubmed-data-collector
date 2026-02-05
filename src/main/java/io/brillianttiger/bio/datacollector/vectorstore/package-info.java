/**
 * 벡터 저장소 모듈 / Vector Store module
 *
 * KR: 논문 임베딩 생성 및 벡터 데이터베이스 관리를 위한 모듈
 * EN: Module for article embedding generation and vector database management
 */
@org.springframework.modulith.ApplicationModule(
    displayName = "Vector Store",
    allowedDependencies = {"pubmed"},
    type = org.springframework.modulith.ApplicationModule.Type.OPEN
)
package io.brillianttiger.bio.datacollector.vectorstore;
