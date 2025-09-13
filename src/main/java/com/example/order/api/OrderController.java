package com.example.order.api;

import com.example.order.api.dto.CreateOrderRequest;
import com.example.order.api.dto.OrderResponse;
import com.example.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Create order and publish event")
    public ResponseEntity<OrderResponse> create(@RequestBody @Valid CreateOrderRequest req) {
        return ResponseEntity.ok(orderService.create(req));
    }
}
