package io.brillianttiger.bio.datacollector.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI (Swagger) 설정 / OpenAPI (Swagger) Configuration
 *
 * KR: Swagger UI 및 API 문서 설정
 * EN: Configuration for Swagger UI and API documentation
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pubmedDataCollectorOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("PubMed Data Collector API")
                        .description("""
                                PubMed 논문 데이터 수집 및 벡터 검색 API

                                ## 주요 기능
                                - 논문 조회 및 검색
                                - 벡터 유사도 검색 (OpenAI/AWS Titan)
                                - MeSH Term 필터링
                                - 통계 정보

                                ## Features
                                - Article query and search
                                - Vector similarity search (OpenAI/AWS Titan)
                                - MeSH term filtering
                                - Statistics
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Yeongyu Yang")
                                .email("ygyang0302@gmail.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server"),
                        new Server()
                                .url("https://api.example.com")
                                .description("Production Server (예시)")
                ));
    }
}
