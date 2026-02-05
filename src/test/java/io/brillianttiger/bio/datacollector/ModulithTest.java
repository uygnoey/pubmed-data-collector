package io.brillianttiger.bio.datacollector;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * Spring Modulith 모듈 구조 테스트 / Spring Modulith module structure test
 *
 * KR: 모듈 구조가 올바르게 정의되었는지 검증
 * EN: Validates that module structure is correctly defined
 */
public class ModulithTest {

    @Test
    void verifyModuleStructure() {
        ApplicationModules modules = ApplicationModules.of("io.brillianttiger.bio.datacollector");

        // 모듈 출력 / Print modules
        System.out.println("\n=== Detected Modules ===");
        modules.forEach(module -> {
            System.out.println("Module: " + module.getName());
            System.out.println("  Base Package: " + module.getBasePackage());
            System.out.println();
        });

        // 모듈 구조 검증 / Verify module structure
        try {
            modules.verify();
            System.out.println("✅ Module structure is valid!");
        } catch (Exception e) {
            System.err.println("❌ Module violations detected:");
            System.err.println("Exception type: " + e.getClass().getName());
            System.err.println("\n=== Full Error Message ===");
            System.err.println(e.getMessage());
            System.err.println("\n=== Stack Trace ===");
            e.printStackTrace();

            // Print first 10 lines of message for clarity
            String[] lines = e.getMessage().split("\n");
            System.err.println("\n=== First 10 Violations ===");
            for (int i = 0; i < Math.min(10, lines.length); i++) {
                System.err.println(lines[i]);
            }

            throw e;
        }
    }

    @Test
    void generateModuleDocumentation() {
        ApplicationModules modules = ApplicationModules.of("io.brillianttiger.bio.datacollector");

        // 모듈 문서 생성 / Generate module documentation
        new Documenter(modules)
            .writeModulesAsPlantUml()
            .writeIndividualModulesAsPlantUml();

        System.out.println("Module documentation generated in target/modulith-docs");
    }
}
