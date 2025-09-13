package com.example.order.service;

import com.example.order.api.dto.CreateOrderRequest;
import com.example.order.api.dto.OrderResponse;
import com.example.order.kafka.OrderProducer;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class OrderService {

    private final OrderProducer orderProducer;

    public OrderService(OrderProducer orderProducer) {
        this.orderProducer = orderProducer;
    }

    public OrderResponse create(CreateOrderRequest req) {
        String orderId = UUID.randomUUID().toString();
        orderProducer.publishOrderCreated(orderId, req);
        return new OrderResponse(orderId, "CREATED");
    }
}
