package com.example.order.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderConsumer {

    @KafkaListener(topics = "${app.kafka.topic:order.created}", groupId = "audit")
    public void onOrderCreated(ConsumerRecord<String, Object> record) {
        System.out.println("Order event consumed: key=" + record.key() + ", value=" + record.value());
    }
}
