package com.fintrack.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * FinTrack — Eureka Service Discovery Server
 *
 * What this does:
 *   Every other microservice (user-service, transaction-service, etc.) registers
 *   itself here when it starts up, announcing: "I'm alive and my address is X."
 *
 *   The API Gateway queries Eureka to find those addresses, so you can add or
 *   remove service instances without touching any config files.
 *
 * @EnableEurekaServer  — the single annotation that turns this into a registry.
 *                        Without it, this would just be an empty Spring Boot app.
 * @SpringBootApplication — enables component scanning, auto-configuration, etc.
 */
@EnableEurekaServer
@SpringBootApplication
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
