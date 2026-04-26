package com.smartretail.smart_retail_inventory.Service;

//import Model.Order;

import com.smartretail.smart_retail_inventory.Model.Order;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Order (purchase order) operations.
 */
public interface OrderService {

    Order createOrder(Order order);

    Order updateOrder(Long id, Order order);

    Optional<Order> getOrderById(Long id);

    Optional<Order> getOrderByNumber(String orderNumber);

    List<Order> getAllOrders();

    List<Order> getOrdersBySupplier(Long supplierId);

    List<Order> getOrdersByStatus(Order.OrderStatus status);

    List<Order> getOrdersByDateRange(LocalDate startDate, LocalDate endDate);

    List<Order> getPendingOrders();

    List<Order> getOverdueOrders();

    void deleteOrder(Long id);

    Order receiveOrder(Long orderId);

    Order updateOrderStatus(Long orderId, Order.OrderStatus status);

    Long countOrdersByStatus(Order.OrderStatus status);

    BigDecimal getTotalOrderValue(LocalDate startDate, LocalDate endDate);

    boolean existsByOrderNumber(String orderNumber);
}
