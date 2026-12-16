package org.knnk.pos.catalog;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.knnk.pos.common.web.PageResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.knnk.pos.catalog.service.CatalogService;
import org.knnk.pos.catalog.web.CatalogController;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class CatalogControllerTest {

    MockMvc mvc;
    CatalogService catalogService;

    @BeforeEach
    void setUp() {
        catalogService = mock(CatalogService.class);
        mvc = MockMvcBuilders.standaloneSetup(new CatalogController(catalogService)).build();
    }

    @Test
    void listProductsReturnsOk() throws Exception {
        when(catalogService.listProducts(org.mockito.ArgumentMatchers.any())).thenReturn(new PageResponse<>(List.of(), 0, 20, 0, 0));
        mvc.perform(get("/api/v1/products")).andExpect(status().isOk());
    }
}
