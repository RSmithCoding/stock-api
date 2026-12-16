package com.rsmithcoding.stock_api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record AddProductRequest(
        @NotBlank String name,
        @Positive double price,
        @PositiveOrZero int quantity,
        @PositiveOrZero int reorder) { }
