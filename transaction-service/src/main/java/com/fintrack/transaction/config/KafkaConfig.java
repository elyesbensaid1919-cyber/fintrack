package com.fintrack.transaction.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * KafkaConfig — declares the Kafka topic this service owns.
 *
 * Why declare topics in code?
 *   Kafka can auto-create topics when a producer first writes to them,
 *   but auto-created topics use default settings (1 partition, replication 1).
 *   Declaring topics explicitly lets you control those settings and ensures
 *   the topic exists before the first message is sent.
 *
 * Why only the producer's topic here?
 *   transaction-service PRODUCES to "transaction.created".
 *   It does NOT consume any topics — so no @KafkaListener here.
 *   budget-service will declare and consume this topic on its side.
 */
@Configuration
public class KafkaConfig {

    public static final String TRANSACTION_CREATED_TOPIC = "transaction.created";

    @Bean
    public NewTopic transactionCreatedTopic() {
        return TopicBuilder.name(TRANSACTION_CREATED_TOPIC)
                .partitions(1)      // 1 partition is fine for this scale
                .replicas(1)        // 1 replica (we have 1 Kafka broker locally)
                .build();
    }
}
