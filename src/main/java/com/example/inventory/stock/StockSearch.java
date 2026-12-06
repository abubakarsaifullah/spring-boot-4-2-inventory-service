package com.example.inventory.stock;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** The body of a QUERY request: a structured, side-effect-free search. */
public record StockSearch(
        @NotBlank String warehouse,
        @Min(0) int minQuantity) {
}
