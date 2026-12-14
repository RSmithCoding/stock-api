package com.rsmithcoding.stock_api;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(int quantity) {
        super("Sorry only " + quantity + " left");
    }
}
