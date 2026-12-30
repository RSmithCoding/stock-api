package com.rsmithcoding.stock_api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record AddProductRequest(
        @NotBlank(message = "Name can not be empty") String name,
        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than 0")
        BigDecimal price,
        @PositiveOrZero(message = "Quantity has to be 0 or more") int quantity,
        @PositiveOrZero(message = "Reorder amount has to be 0 or more") int reorder) { }
