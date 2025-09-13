package com.example.order.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record OrderItemDto(
        @NotBlank String sku,
        @Min(1) int qty
) {}
