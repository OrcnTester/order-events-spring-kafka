package com.example.order.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Value("${app.kafka.topic:order.created}")
    private String topicName;

    @Bean
    public NewTopic orderCreatedTopic() {
        return TopicBuilder.name(topicName).partitions(1).replicas(1).build();
    }
}
