package com.example.order.kafka;

import com.example.order.api.dto.CreateOrderRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrderProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public OrderProducer(KafkaTemplate<String, Object> kafkaTemplate,
                         @Value("${app.kafka.topic:order.created}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publishOrderCreated(String orderId, CreateOrderRequest req) {
        var payload = Map.of(
                "eventType", "order.created",
                "orderId", orderId,
                "customerId", req.customerId(),
                "currency", req.currency(),
                "total", req.total()
        );
        kafkaTemplate.send(topic, orderId, payload);
    }
}
