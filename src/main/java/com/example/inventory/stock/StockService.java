package com.example.inventory.stock;

import com.example.inventory.config.InventoryProperties;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StockService {

    private final StockRepository repository;
    private final InventoryProperties properties;

    public StockService(StockRepository repository, InventoryProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @Transactional
    public ImportResult importItems(List<StockItem> items) {
        if (items.size() > properties.maxBatchSize()) {
            // ResponseStatusException keeps its status and detail in the problem response.
            throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE,
                    "An import may contain at most " + properties.maxBatchSize() + " items");
        }
        var rows = items.stream()
                .map(item -> new StockRepository.StockRow(
                        item.sku(), item.warehouse(), item.quantity(), properties.importSource()))
                .toList();
        int written = repository.upsertAll(rows);
        return new ImportResult(items.size(), written, properties.importSource());
    }

    public List<StockItem> search(StockSearch search) {
        return repository.search(search);
    }

    public List<StockItem> findBySku(String sku) {
        List<StockItem> items = repository.findBySku(sku);
        if (items.isEmpty()) {
            throw new StockItemNotFoundException(sku);
        }
        return items;
    }

    public record ImportResult(int received, int written, String source) {
    }
}
