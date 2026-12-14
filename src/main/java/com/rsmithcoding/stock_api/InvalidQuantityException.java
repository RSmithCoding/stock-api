package com.rsmithcoding.stock_api;

public class InvalidQuantityException extends RuntimeException {
    public InvalidQuantityException(int quantity) {
        super("Please enter a valid quantity " + quantity + " is not higher than 0");
    }
}
