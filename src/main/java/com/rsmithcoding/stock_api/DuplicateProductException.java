package com.rsmithcoding.stock_api;

public class DuplicateProductException extends RuntimeException {
    public DuplicateProductException(String message) {
        super("Product with name " + name + " already exists");
    }
}
