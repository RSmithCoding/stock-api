package com.rsmithcoding.stock_api;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Product {
    @Id
    @GeneratedValue
    private Long id;
    @Column(unique = true, nullable = false)
    private String name;
    @Column(nullable = false)
    private double price;
    @Column(nullable = false)
    private int quantity;
    @Column(nullable = false)
    private int reorder;

    public Product(String name, double price, int quantity, int reorder){
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.reorder = reorder;
    }

    public Product(){}


    @Override
    public String toString(){
        return "%-20s £ %-12.2f %-14d %-14d £ %.2f".formatted(this.name, this.price, this.quantity, this.reorder, this.stockValue());
    }

    public void addStock(int amount){
        this.quantity += amount;
    }

    public void downStock(int amount){
        this.quantity -= amount;
    }

    public boolean checkStock(int amount){
        return this.quantity >= amount;
    }

    public boolean levelIsLow(){
        return this.quantity <= this.reorder;
    }

    public double stockValue(){
        return this.price * this.quantity;
    }

    public String getName(){
        return this.name;
    }

    public double getPrice(){
        return this.price;
    }

    public int getQuantity(){
        return this.quantity;
    }

    public int getReorder(){
        return this.reorder;
    }

    public Long getId(){
        return this.id;
    }
}
