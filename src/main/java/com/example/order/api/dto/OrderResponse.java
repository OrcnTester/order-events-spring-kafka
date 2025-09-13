package com.example.order.api.dto;

public record OrderResponse(
        String orderId,
        String status
) {}
