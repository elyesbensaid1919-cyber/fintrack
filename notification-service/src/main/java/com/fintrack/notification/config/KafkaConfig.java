package com.fintrack.notification.config;

import com.fintrack.notification.event.BudgetAlertEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

/**
 * KafkaConfig — consumer-only configuration.
 *
 * notification-service only CONSUMES "budget.alert" — it never produces
 * to any topic. No KafkaTemplate bean needed here.
 *
 * The consumer group "notification-service-group" is separate from
 * "budget-service-group" — each service gets its own independent
 * read cursor on the same topic. Both will receive every budget.alert
 * message if you ever add another consumer in the future.
 */
@Configuration
public class KafkaConfig {

    public static final String BUDGET_ALERT_TOPIC = "budget.alert";

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public ConsumerFactory<String, BudgetAlertEvent> budgetAlertConsumerFactory() {
        JsonDeserializer<BudgetAlertEvent> deserializer =
                new JsonDeserializer<>(BudgetAlertEvent.class, false);
        deserializer.addTrustedPackages(
                "com.fintrack.budget.event",
                "com.fintrack.notification.event"
        );

        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,  bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG,            "notification-service-group");
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,   "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                JsonDeserializer.class);

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, BudgetAlertEvent>
            kafkaListenerContainerFactory() {

        var factory = new ConcurrentKafkaListenerContainerFactory<String, BudgetAlertEvent>();
        factory.setConsumerFactory(budgetAlertConsumerFactory());
        return factory;
    }
}
