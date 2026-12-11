package com.rsmithcoding.stock_api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final StockService stockService;

    public ProductController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    public List<Product> findAll() {
        return stockService.findAll();
    }

    @GetMapping("/low-stock")
    public List<Product> findLowStock() {
        return stockService.findLowStock();
    }

    @GetMapping("/{name}")
    public Product findByName(@PathVariable String name) {
        return stockService.findByName(name);
    }

    @GetMapping("/total-value")
    public double totalStockValue(){
        return stockService.totalStockValue();
    }
}
