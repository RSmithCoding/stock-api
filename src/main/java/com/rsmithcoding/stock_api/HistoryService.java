package com.rsmithcoding.stock_api;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class HistoryService {

    private final HistoryRepository historyRepository;

    public HistoryService(HistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public void record(String status, String name, BigDecimal price, int quantity) {
        HistoryItem history = new HistoryItem(status, name, price, quantity);
        historyRepository.save(history);
    }

    public List<HistoryItem> findAll() {
        return historyRepository.findAll();
    }

    public List<HistoryItem> findAllByStatus(String status) {
        return historyRepository.findByStatus(status);
    }

    public BigDecimal grandTotal(String status) {
        BigDecimal total = BigDecimal.ZERO;
        for(HistoryItem item : historyRepository.findAll()) {
            if (status.equals("all") || item.getStatus().equals(status)) {
                total = total.add(item.lineTotal());
            }
        }
        return total;
    }


}
