package com.rsmithcoding.stock_api;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    void checkStockIsTrueWhenEnoughStock(){
        Product product = new Product("pens", new BigDecimal("0.80"), 10, 5);

        assertTrue(product.checkStock(5));
    }

    @Test
    void checkStockIsFalseWhenNotEnoughStock(){
        Product product = new Product("pens", new BigDecimal("0.80"), 10, 5);

        assertFalse(product.checkStock(12));
    }

    @Test
    void checkStockIsTrueWhenRequestingExactStock(){
        Product product = new Product("pens", new BigDecimal("0.80"), 10, 5);

        assertTrue(product.checkStock(10));
    }

    @Test
    void checkNewStockValueCorrectWhenTakingStock(){
        Product product = new Product("pens", new BigDecimal("0.80"), 10, 5);
        product.downStock(4);

        assertEquals(6, product.getQuantity());
    }

    @Test
    void checkNewStockValueCorrectWhenAddingStock(){
        Product product = new Product("pens", new BigDecimal("0.80"), 10, 5);
        product.addStock(5);

        assertEquals(15, product.getQuantity());
    }

    @Test
    void checkLevelIsLowIsTrueWhenStockAtReorderLevel(){
        Product product = new Product("pens", new BigDecimal("0.80"), 5, 5);

        assertTrue(product.levelIsLow());
    }

    @Test
    void checkLevelIsLowIsFalseWhenStockAboveReorderLevel(){
        Product product = new Product("pens", new BigDecimal("0.80"), 15, 5);

        assertFalse(product.levelIsLow());
    }

    @Test
    void checkStockValueCorrectForQuantityAndPrice(){
        Product product = new Product("pens", new BigDecimal("0.80"), 10, 5);

        assertEquals(0, new BigDecimal("8.00").compareTo(product.stockValue()));
    }
}
