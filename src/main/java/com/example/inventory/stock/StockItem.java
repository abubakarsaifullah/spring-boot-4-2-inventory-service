package com.example.inventory.stock;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record StockItem(
        @NotBlank @Pattern(regexp = "[A-Z0-9-]{3,32}") String sku,
        @NotBlank @Pattern(regexp = "[A-Z0-9-]{2,16}") String warehouse,
        @Min(0) int quantity) {
}
