package com.rsmithcoding.stock_api;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class HistoryItem {
    @Id
    @GeneratedValue
    private Long id;
    private LocalDateTime date;
    private String status;
    private String name;
    private double price;
    private int quantity;

    public HistoryItem(String status, String name, double price, int quantity) {
        this(LocalDateTime.now(), status, name, price, quantity);
    }

    public HistoryItem(LocalDateTime date, String status, String name, double price, int quantity){
        this.date = date;
        this.status = status;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public HistoryItem(){}

    public double lineTotal(){
        return (this.price * this.quantity);
    }

    public LocalDateTime getDate() {
        return this.date;
    }

    public String getStatus() {
        return status;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }
}


