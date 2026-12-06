package com.example.inventory.stock;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;

@Repository
public class StockRepository {

    // H2 upsert: re-importing the same SKU and warehouse replaces the row.
    private static final String UPSERT = """
            MERGE INTO stock_item (sku, warehouse, quantity, source)
            KEY (sku, warehouse)
            VALUES (:sku, :warehouse, :quantity, :source)
            """;

    private final JdbcClient jdbcClient;

    public StockRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /**
     * Spring Framework 7.1: {@code JdbcClient} batch updates. Each record becomes
     * one batch entry; its components are bound to the named parameters.
     */
    public int upsertAll(List<StockRow> rows) {
        int[] counts = jdbcClient.sql(UPSERT)
                .batch()
                .entries(rows)
                .update();
        return Arrays.stream(counts).map(count -> Math.max(count, 0)).sum();
    }

    public List<StockItem> search(StockSearch search) {
        return jdbcClient.sql("""
                        SELECT sku, warehouse, quantity FROM stock_item
                        WHERE warehouse = :warehouse AND quantity >= :minQuantity
                        ORDER BY sku
                        """)
                .paramSource(search)
                .query(StockItem.class)
                .list();
    }

    public List<StockItem> findBySku(String sku) {
        return jdbcClient.sql("""
                        SELECT sku, warehouse, quantity FROM stock_item
                        WHERE sku = :sku ORDER BY warehouse
                        """)
                .param("sku", sku)
                .query(StockItem.class)
                .list();
    }

    /** One row to write, including where the data came from. */
    public record StockRow(String sku, String warehouse, int quantity, String source) {
    }
}
