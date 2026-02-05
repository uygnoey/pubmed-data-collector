/**
 * REST API 모듈 / REST API module
 *
 * KR: 외부 클라이언트를 위한 REST API 엔드포인트 제공
 * EN: Provides REST API endpoints for external clients
 */
@org.springframework.modulith.ApplicationModule(
    displayName = "REST API",
    allowedDependencies = {"pubmed", "vectorstore"}
)
package io.brillianttiger.bio.datacollector.api;
