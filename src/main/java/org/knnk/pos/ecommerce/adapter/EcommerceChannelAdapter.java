package org.knnk.pos.ecommerce.adapter;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Port for marketplace/web-store integration. A production adapter pulls
 * orders through the provider API; the marketplace adapter normalizes the
 * documented payload shape below.
 */
public interface EcommerceChannelAdapter {

    boolean supports(String channelType);

    NormalizedOrder parse(Map<String, Object> payload);

    record NormalizedOrder(String externalOrderId, BigDecimal totalAmount, String currency) {
    }
}
