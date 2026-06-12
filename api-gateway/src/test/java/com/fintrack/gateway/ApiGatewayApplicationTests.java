package com.fintrack.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

/**
 * Smoke test for the API Gateway.
 *
 * @TestPropertySource overrides the issuer-uri so the test doesn't need
 * a running Keycloak instance to boot the Spring context.
 *
 * Why "spring.security.oauth2.resourceserver.jwt.jwk-set-uri" instead of
 * issuer-uri?  Because issuer-uri triggers a live HTTP call to Keycloak on
 * startup (to fetch the OIDC discovery document). In tests there's no
 * Keycloak, so we swap it for a fake jwk-set-uri — Spring skips the
 * discovery call and the context loads fine.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:9999/fake-jwks",
    "eureka.client.enabled=false",          // No Eureka server in tests
    "spring.cloud.discovery.enabled=false"  // Disable service discovery
})
class ApiGatewayApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the SecurityConfig + route definitions load without errors
    }
}
