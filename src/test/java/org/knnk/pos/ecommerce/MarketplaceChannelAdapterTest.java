package org.knnk.pos.ecommerce;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.knnk.pos.ecommerce.adapter.MarketplaceChannelAdapter;

class MarketplaceChannelAdapterTest {

    MarketplaceChannelAdapter adapter = new MarketplaceChannelAdapter();

    @Test
    void normalizesMarketplacePayload() {
        assertTrue(adapter.supports("MARKETPLACE"));
        assertTrue(adapter.supports("WEB"));

        var order = adapter.parse(Map.of("orderId", "EXT-1", "total", 12.5, "currency", "EUR"));

        assertEquals("EXT-1", order.externalOrderId());
        assertEquals(0, order.totalAmount().compareTo(new BigDecimal("12.5")));
        assertEquals("EUR", order.currency());
    }

    @Test
    void rejectsPayloadWithoutOrderId() {
        assertThrows(IllegalArgumentException.class, () -> adapter.parse(Map.of("total", 1)));
    }
}
