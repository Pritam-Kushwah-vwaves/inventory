package com.smartretail.smart_retail_inventory.Model;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

/**
 * Accepts blank or unknown JSON values for order status without throwing; service layer can default to PENDING.
 */
public class OrderStatusJsonDeserializer extends JsonDeserializer<Order.OrderStatus> {

    @Override
    public Order.OrderStatus deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String v = p.getValueAsString();
        if (v == null || v.isBlank()) {
            return null;
        }
        try {
            return Order.OrderStatus.valueOf(v.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
