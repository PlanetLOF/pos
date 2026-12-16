package org.knnk.pos.ecommerce.adapter;

import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Normalizes marketplace/web payloads: {"orderId": "...", "total": 12.50, "currency": "USD"} */
@Component
public class MarketplaceChannelAdapter implements EcommerceChannelAdapter {

    @Override
    public boolean supports(String channelType) {
        return "MARKETPLACE".equalsIgnoreCase(channelType) || "WEB".equalsIgnoreCase(channelType);
    }

    @Override
    public NormalizedOrder parse(Map<String, Object> payload) {
        Object orderId = payload.get("orderId");
        if (orderId == null || orderId.toString().isBlank()) {
            throw new IllegalArgumentException("orderId is required");
        }
        BigDecimal total = new BigDecimal(String.valueOf(payload.getOrDefault("total", "0")));
        String currency = String.valueOf(payload.getOrDefault("currency", "USD"));
        return new NormalizedOrder(orderId.toString(), total, currency);
    }
}
