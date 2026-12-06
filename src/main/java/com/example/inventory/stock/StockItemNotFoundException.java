package com.example.inventory.stock;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND, reason = "No stock is recorded for this SKU")
public class StockItemNotFoundException extends RuntimeException {

    public StockItemNotFoundException(String sku) {
        super("No stock for " + sku);
    }
}
