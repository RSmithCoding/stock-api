package com.rsmithcoding.stock_api;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class StockService {

    private final ProductRepository productRepository;
    private final HistoryService historyService;

    public StockService(ProductRepository productRepository, HistoryService historyService) {

        this.productRepository = productRepository;
        this.historyService = historyService;
    }

    public Product findByName(String name) {

        return productRepository.findByName(name)
                .orElseThrow(() -> new ProductNotFoundException(name));

    }

    public List<Product> findAll(){
        return productRepository.findAll();
    }

    public BigDecimal totalStockValue(){
        BigDecimal total = BigDecimal.ZERO;
        for(Product product : productRepository.findAll()){
            total = total.add(product.stockValue());
        }
        return total;
    }

    public List<Product> findLowStock(){

        List<Product> lowStock = new ArrayList<>();

        for(Product product : productRepository.findAll()) {
            if(product.levelIsLow()){
                lowStock.add(product);
            }
        }
        return lowStock;

    }
    public Product addProduct(String name, BigDecimal price, int quantity, int reorder) {

        Product product = new Product(name, price, quantity, reorder);

        if(productRepository.findByName(name).isPresent()) {
            throw new DuplicateProductException(name);
        }
        return productRepository.save(product);
    }

    @Transactional
    public Product sellProduct(String name, int quantity){

        Product product = findByName(name);

        if(!product.checkStock(quantity)){
            throw new InsufficientStockException(product.getName(), product.getQuantity());
        }
        else{
            product.downStock(quantity);
            Product savedProduct = productRepository.save(product);
            historyService.record("sale", product.getName(), product.getPrice(), quantity);
            return savedProduct;
        }
    }

    @Transactional
    public Product receiveProduct(String name, int quantity){

        Product product = findByName(name);
        product.addStock(quantity);
        Product savedProduct = productRepository.save(product);
        historyService.record("delivery", product.getName(), product.getPrice(), quantity);
        return savedProduct;
    }
}

