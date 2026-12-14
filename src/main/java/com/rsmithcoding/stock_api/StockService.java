package com.rsmithcoding.stock_api;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class StockService {

    private final ProductRepository productRepository;

    public StockService(ProductRepository productRepository){
        this.productRepository = productRepository;
    }

    public Product findByName(String name) {

        return productRepository.findByName(name)
                .orElseThrow(() -> new ProductNotFoundException("Product with name " + name + " not found"));

    }

    public List<Product> findAll(){
        return productRepository.findAll();
    }

    public double totalStockValue(){
        double total = 0;
        for(Product product : productRepository.findAll()){
            total += product.stockValue();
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
    public Product addProduct(String name, double price, int quantity, int reorder) {

        Product product = new Product(name, price, quantity, reorder);

        if(productRepository.findByName(name).isPresent()) {
            throw new DuplicateProductException("Product with name " + name + " already exists");
        }
        else {
            return productRepository.save(new Product(name, price, quantity, reorder));
        }
    }

    public Product sellProduct(String name, int quantity){

        Product product = findByName(name);

        if(!product.checkStock(quantity)){
            throw new InsufficientStockException("Sorry only " + product.getQuantity() + " left");
        }
        else{
            product.downStock(quantity);
            return productRepository.save(product);
        }
    }

    public Product receiveProduct(String name, int quantity){

        Product product = findByName(name);
        product.addStock(quantity);
        return productRepository.save(product);
    }
}

