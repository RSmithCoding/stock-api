package com.rsmithcoding.stock_api;

import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class Starter implements CommandLineRunner{

    private final ProductRepository productRepository;

    public Starter(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args){
        if(productRepository.count() == 0){
            productRepository.save(new Product("pens",0.80,50,20));
            productRepository.save(new Product("notebooks",2.50,15,10));
            productRepository.save(new Product("staplers",6.00,4,5));
        }
    }
}
