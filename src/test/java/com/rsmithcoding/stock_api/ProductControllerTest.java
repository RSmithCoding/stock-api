package com.rsmithcoding.stock_api;

import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StockService stockService;

    @Test
    void sellWithZeroQuantityReturns400() throws Exception {
        mockMvc.perform(post("/products/pens/sell")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Quantity must be greater than 0"));

        verify(stockService, never()).sellProduct(any(), anyInt());
    }

    @Test
    void productNotFoundReturns404() throws Exception {
        when(stockService.findByName("glue")).thenThrow(new ProductNotFoundException("glue"));

        mockMvc.perform(get("/products/glue"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Product with name glue not found"));
    }

    @Test
    void sellReturns200AndProduct() throws Exception {
        when(stockService.sellProduct("pens", 10)).thenReturn(new Product("pens", new BigDecimal("0.80"), 40, 10));

        mockMvc.perform(post("/products/pens/sell")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(40));
    }

    @Test
    void addProductReturns201() throws Exception {
        when(stockService.addProduct("pencils", new BigDecimal("0.50"), 50, 10)).thenReturn(new Product("pencils", new BigDecimal("0.50"), 50, 10));

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"pencils\",\"price\":0.50,\"quantity\":50,\"reorder\":10}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("pencils"));
    }

}
