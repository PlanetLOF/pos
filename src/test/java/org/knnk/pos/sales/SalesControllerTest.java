package org.knnk.pos.sales;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.knnk.pos.sales.dto.SalesDtos.SaleResponse;
import org.knnk.pos.sales.service.SalesService;
import org.knnk.pos.sales.web.SalesController;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class SalesControllerTest {

    MockMvc mvc;
    SalesService salesService;

    @BeforeEach
    void setUp() {
        salesService = mock(SalesService.class);
        mvc = MockMvcBuilders.standaloneSetup(new SalesController(salesService)).build();
    }

    @Test
    void createSaleReturnsCreated() throws Exception {
        UUID storeId = UUID.randomUUID();
        when(salesService.createSale(any(), any())).thenReturn(new SaleResponse(UUID.randomUUID(), storeId, null, null, null, "OPEN", BigDecimal.ZERO, "USD", List.of(), List.of()));
        mvc.perform(post("/api/v1/sales")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"storeId\":\"" + storeId + "\",\"currency\":\"USD\"}"))
            .andExpect(status().isCreated());
    }
}
