package com.rsmithcoding.stock_api;

public record AddProductRequest(String name, double price, int quantity, int reorder) {
}
