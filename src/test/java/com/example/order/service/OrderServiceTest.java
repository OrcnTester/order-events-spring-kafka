package com.example.order.service;

import com.example.order.api.dto.CreateOrderRequest;
import com.example.order.api.dto.OrderItemDto;
import com.example.order.kafka.OrderProducer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class OrderServiceTest {

    @Test
    void create_shouldPublishEvent_andReturnCreated() {
        OrderProducer producer = mock(OrderProducer.class);
        OrderService service = new OrderService(producer);

        CreateOrderRequest req = new CreateOrderRequest(
                "c-1",
                List.of(new OrderItemDto("SKU-1", 2)),
                "TRY",
                new BigDecimal("100.00")
        );

        var res = service.create(req);

        assertNotNull(res.orderId());
        assertEquals("CREATED", res.status());

        verify(producer, times(1)).publishOrderCreated(eq(res.orderId()), eq(req));
    }
}
