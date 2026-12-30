package com.rsmithcoding.stock_api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private HistoryService historyService;

    @InjectMocks
    private StockService stockService;

    @Test
    void sellThrowsWhenNotEnoughStock() {
        Product pens = new Product("pens", new BigDecimal("0.80"), 10, 5);
        when(productRepository.findByName("pens")).thenReturn(Optional.of(pens));

        assertThrows(InsufficientStockException.class,
                () -> stockService.sellProduct("pens", 20));

        verify(productRepository, never()).save(any());
        verify(historyService, never()).record(any(), any(), any(),anyInt());
    }

    @Test
    void sellThrowsWhenProductNotFound() {
        when(productRepository.findByName("rubbers")).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> stockService.sellProduct("rubbers", 20));

        verify(productRepository, never()).save(any());
        verify(historyService, never()).record(any(), any(), any(),anyInt());
    }

    @Test
    void sellReducesStockWhenSuccessful() {
        Product pens = new Product("pens", new BigDecimal("0.80"), 10, 5);

        when(productRepository.findByName("pens")).thenReturn(Optional.of(pens));
        when(productRepository.save(any())).thenReturn(pens);

        stockService.sellProduct("pens", 5);

        assertEquals(5, pens.getQuantity());
        verify(productRepository).save(pens);
    }

    @Test
    void sellRecordsHistoryWhenSuccessful() {
        Product pens = new Product("pens", new BigDecimal("0.80"), 10, 5);

        when(productRepository.findByName("pens")).thenReturn(Optional.of(pens));

        stockService.sellProduct("pens", 5);

        verify(historyService).record("sale", "pens", new BigDecimal("0.80"), 5);
    }

    @Test
    void receiveAddsStockAndRecordsDelivery() {
        Product pens = new Product("pens", new BigDecimal("0.80"), 10, 5);

        when(productRepository.findByName("pens")).thenReturn(Optional.of(pens));
        when(productRepository.save(any())).thenReturn(pens);

        stockService.receiveProduct("pens", 5);
        assertEquals(15, pens.getQuantity());

        verify(historyService).record("delivery", "pens", new BigDecimal("0.80"), 5);
    }

    @Test
    void addingDuplicateThrowsDuplicateProduct() {
        Product pens = new Product("pens", new BigDecimal("0.80"), 10, 5);

        when(productRepository.findByName("pens")).thenReturn(Optional.of(pens));

        assertThrows(DuplicateProductException.class,
                () -> stockService.addProduct("pens", new BigDecimal("0.80"), 20, 4));

        verify(productRepository, never()).save(any());
    }
}
