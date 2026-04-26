package com.smartretail.smart_retail_inventory.Model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Maps DB values to {@link Order.OrderStatus}. Blank or unknown values become {@link Order.OrderStatus#PENDING}
 * so invalid legacy seed data (e.g. empty string from bad ENUM inserts) does not break reads.
 */
@Converter(autoApply = false)
public class OrderStatusJpaConverter implements AttributeConverter<Order.OrderStatus, String> {

    @Override
    public String convertToDatabaseColumn(Order.OrderStatus attribute) {
        return attribute == null ? null : attribute.name();
    }

    @Override
    public Order.OrderStatus convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return Order.OrderStatus.PENDING;
        }
        try {
            return Order.OrderStatus.valueOf(dbData.trim());
        } catch (IllegalArgumentException e) {
            return Order.OrderStatus.PENDING;
        }
    }
}
