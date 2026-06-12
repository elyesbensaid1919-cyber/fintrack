package com.fintrack.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * FinTrack — API Gateway
 *
 * No @EnableEurekaClient needed — Spring Cloud auto-detects the Eureka
 * dependency on the classpath and registers this service automatically.
 *
 * No @EnableWebFlux needed — spring-cloud-starter-gateway activates
 * WebFlux automatically.
 *
 * All routing and security logic lives in:
 *   - application.yml     (route definitions)
 *   - SecurityConfig.java (JWT enforcement rules)
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
