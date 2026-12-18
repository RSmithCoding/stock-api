package com.rsmithcoding.stock_api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record AddProductRequest(
        @NotBlank(message = "Name can not be empty") String name,
        @Positive(message = "Price can not be a negative number") double price,
        @PositiveOrZero(message = "Quantity has to 0 or more") int quantity,
        @PositiveOrZero(message = "Reorder amount has to be 0 or more") int reorder) { }
