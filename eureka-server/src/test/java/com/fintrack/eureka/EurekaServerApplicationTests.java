package com.fintrack.eureka;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test — verifies the Spring context loads without errors.
 * If the pom.xml dependencies or application.yml are broken, this test fails.
 */
@SpringBootTest
class EurekaServerApplicationTests {

    @Test
    void contextLoads() {
        // No assertions needed — if the context fails to start, Spring throws
        // an exception and the test fails automatically.
    }
}
