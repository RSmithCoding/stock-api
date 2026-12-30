package com.rsmithcoding.stock_api;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/history")
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public List<HistoryItem> getHistoryItem(@RequestParam(required = false) String status){
        if(status == null) {
            return historyService.findAll();
        }
        else return historyService.findAllByStatus(status);
    }

    @GetMapping("/total")
    public BigDecimal grandTotal(@RequestParam(required = false) String status){
        if (status == null) {
            return historyService.grandTotal("all");
        }
        else return historyService.grandTotal(status);
    }
}
