package com.rsmithcoding.stock_api;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class Starter implements CommandLineRunner{

    private final ProductRepository productRepository;

    public Starter(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args){
        if(productRepository.count() == 0){
            productRepository.save(new Product("pens",new BigDecimal("0.80"),50,20));
            productRepository.save(new Product("notebooks",new BigDecimal("2.50"),15,10));
            productRepository.save(new Product("staplers",new BigDecimal("6.00"),4,5));
        }
    }
}
