package com.rsmithcoding.stock_api;

import jakarta.validation.constraints.Positive;

public record QuantityRequest(@Positive int quantity) {
}
