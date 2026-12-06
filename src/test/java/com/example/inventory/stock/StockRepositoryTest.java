package com.example.inventory.stock;

import com.example.inventory.stock.StockRepository.StockRow;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@Import(StockRepository.class)
class StockRepositoryTest {

    @Autowired
    StockRepository repository;

    @Test
    void batchUpsertWritesEveryEntry() {
        int written = repository.upsertAll(List.of(
                new StockRow("BOLT-M8", "LHR-1", 120, "test"),
                new StockRow("NUT-M8", "LHR-1", 8, "test"),
                new StockRow("BOLT-M8", "MAN-2", 40, "test")));

        assertThat(written).isEqualTo(3);
        assertThat(repository.findBySku("BOLT-M8"))
                .extracting(StockItem::warehouse)
                .containsExactly("LHR-1", "MAN-2");
    }

    @Test
    void reimportingTheSameKeyReplacesTheQuantity() {
        repository.upsertAll(List.of(new StockRow("BOLT-M8", "LHR-1", 120, "test")));
        repository.upsertAll(List.of(new StockRow("BOLT-M8", "LHR-1", 95, "test")));

        assertThat(repository.findBySku("BOLT-M8"))
                .containsExactly(new StockItem("BOLT-M8", "LHR-1", 95));
    }

    @Test
    void searchFiltersByWarehouseAndMinimumQuantity() {
        repository.upsertAll(List.of(
                new StockRow("BOLT-M8", "LHR-1", 120, "test"),
                new StockRow("NUT-M8", "LHR-1", 8, "test"),
                new StockRow("WASHER-M8", "MAN-2", 300, "test")));

        assertThat(repository.search(new StockSearch("LHR-1", 10)))
                .containsExactly(new StockItem("BOLT-M8", "LHR-1", 120));
    }
}
