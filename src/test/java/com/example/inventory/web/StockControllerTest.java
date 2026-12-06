package com.example.inventory.web;

import com.example.inventory.stock.StockItem;
import com.example.inventory.stock.StockItemNotFoundException;
import com.example.inventory.stock.StockSearch;
import com.example.inventory.stock.StockService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StockController.class)
class StockControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    StockService service;

    @Test
    void queryMethodCarriesTheSearchInTheBody() throws Exception {
        when(service.search(new StockSearch("LHR-1", 10)))
                .thenReturn(List.of(new StockItem("BOLT-M8", "LHR-1", 120)));

        mvc.perform(request(HttpMethod.QUERY, "/api/stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"warehouse": "LHR-1", "minQuantity": 10}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("BOLT-M8"))
                .andExpect(jsonPath("$[0].quantity").value(120));
    }

    @Test
    void unhandledExceptionsBecomeGenericProblemDetails() throws Exception {
        when(service.findBySku("BOLT-M8")).thenThrow(
                new IllegalStateException("Ledger at https://ledger.internal:8443 refused the lookup"));

        mvc.perform(get("/api/stock/BOLT-M8"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.title").value("Internal Server Error"))
                .andExpect(jsonPath("$.detail").doesNotExist())
                .andExpect(content().string(not(containsString("ledger.internal"))));
    }

    @Test
    void responseStatusAnnotationKeepsItsStatusAndReason() throws Exception {
        when(service.findBySku("NOPE-1")).thenThrow(new StockItemNotFoundException("NOPE-1"));

        mvc.perform(get("/api/stock/NOPE-1"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("No stock is recorded for this SKU"))
                // Spring Framework 7.1 no longer copies the request path into "instance".
                .andExpect(jsonPath("$.instance").doesNotExist());
    }

    @Test
    void responseStatusExceptionKeepsItsDetail() throws Exception {
        when(service.importItems(anyList())).thenThrow(new ResponseStatusException(
                HttpStatus.CONTENT_TOO_LARGE, "An import may contain at most 500 items"));

        mvc.perform(post("/api/stock/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"items": [{"sku": "BOLT-M8", "warehouse": "LHR-1", "quantity": 1}]}
                                """))
                .andExpect(status().isContentTooLarge())
                .andExpect(jsonPath("$.detail").value("An import may contain at most 500 items"));
    }

    @Test
    void invalidImportIsRejectedAsBadRequest() throws Exception {
        mvc.perform(post("/api/stock/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"items": [{"sku": "bad sku", "warehouse": "LHR-1", "quantity": -1}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }
}
