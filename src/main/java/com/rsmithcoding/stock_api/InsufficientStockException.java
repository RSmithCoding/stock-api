package com.rsmithcoding.stock_api;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String name, int quantity) {
        super("Sorry not enough " + name + " only " + quantity + " left");
    }
}
