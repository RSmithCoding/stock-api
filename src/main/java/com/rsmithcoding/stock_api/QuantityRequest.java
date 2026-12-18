package com.rsmithcoding.stock_api;

import jakarta.validation.constraints.Positive;

public record QuantityRequest(@Positive(message = "Quantity must be greater than 0") int quantity) {
}
