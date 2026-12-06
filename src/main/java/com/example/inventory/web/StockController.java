package com.example.inventory.web;

import com.example.inventory.stock.StockItem;
import com.example.inventory.stock.StockSearch;
import com.example.inventory.stock.StockService;
import com.example.inventory.stock.StockService.ImportResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final StockService service;

    public StockController(StockService service) {
        this.service = service;
    }

    @PostMapping("/import")
    ResponseEntity<ImportResult> importItems(@Valid @RequestBody ImportRequest request) {
        return ResponseEntity.ok(service.importItems(request.items()));
    }

    /**
     * Spring Framework 7.1: the HTTP QUERY method. Safe and idempotent like GET,
     * but the search criteria travel in a request body instead of the URL.
     */
    @RequestMapping(method = RequestMethod.QUERY, consumes = MediaType.APPLICATION_JSON_VALUE)
    List<StockItem> search(@Valid @RequestBody StockSearch search) {
        return service.search(search);
    }

    @GetMapping("/{sku}")
    List<StockItem> findBySku(@PathVariable String sku) {
        return service.findBySku(sku);
    }

    public record ImportRequest(@NotEmpty List<@Valid StockItem> items) {
    }
}
