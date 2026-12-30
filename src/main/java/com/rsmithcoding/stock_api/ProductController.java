package com.rsmithcoding.stock_api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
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
    public BigDecimal totalStockValue(){
        return stockService.totalStockValue();
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public Product addProduct(@Valid @RequestBody AddProductRequest addRequest){
        return stockService.addProduct(addRequest.name(), addRequest.price(), addRequest.quantity(), addRequest.reorder());
    }

    @PostMapping("/{name}/sell")
    public Product sellProduct(@PathVariable String name, @Valid @RequestBody QuantityRequest request){
        return stockService.sellProduct(name, request.quantity());
    }

    @PostMapping("/{name}/receive")
    public Product receiveProduct(@PathVariable String name, @Valid @RequestBody QuantityRequest request){
        return stockService.receiveProduct(name, request.quantity());
    }
}
