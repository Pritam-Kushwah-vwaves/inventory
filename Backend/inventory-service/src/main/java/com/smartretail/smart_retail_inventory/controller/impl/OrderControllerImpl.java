package com.smartretail.smart_retail_inventory.controller.impl;

import com.smartretail.smart_retail_inventory.Model.Order;
import com.smartretail.smart_retail_inventory.controller.OrderController;
import com.smartretail.smart_retail_inventory.Service.OrderService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


/**
 * REST Controller for Purchase Order management.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Order Management", description = "APIs for managing supplier orders and procurement")
@CrossOrigin(origins = "*")
public class OrderControllerImpl implements OrderController {

    private final OrderService orderService;

    @Override
    public ResponseEntity<Order> createOrder(Order order) {
        log.info("REST request to create order: {}", order.getOrderNumber());
        Order created = orderService.createOrder(order);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<Order> updateOrder(Long id, Order order) {
        log.info("REST request to update order with ID: {}", id);
        Order updated = orderService.updateOrder(id, order);
        return ResponseEntity.ok(updated);
    }

    @Override
    public ResponseEntity<Order> getOrderById(Long id) {
        return orderService.getOrderById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Order> getOrderByNumber(String orderNumber) {
        return orderService.getOrderByNumber(orderNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @Override
    public ResponseEntity<List<Order>> getOrdersBySupplier(Long supplierId) {
        return ResponseEntity.ok(orderService.getOrdersBySupplier(supplierId));
    }

    @Override
    public ResponseEntity<List<Order>> getOrdersByStatus(Order.OrderStatus status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    @Override
    public ResponseEntity<List<Order>> getOrdersByDateRange(LocalDate startDate, LocalDate endDate) {
        return ResponseEntity.ok(orderService.getOrdersByDateRange(startDate, endDate));
    }

    @Override
    public ResponseEntity<List<Order>> getPendingOrders() {
        return ResponseEntity.ok(orderService.getPendingOrders());
    }

    @Override
    public ResponseEntity<List<Order>> getOverdueOrders() {
        return ResponseEntity.ok(orderService.getOverdueOrders());
    }

    @Override
    public ResponseEntity<Order> receiveOrder(Long id) {
        Order order = orderService.receiveOrder(id);
        return ResponseEntity.ok(order);
    }

    @Override
    public ResponseEntity<Order> updateOrderStatus(Long id, Order.OrderStatus status) {
        Order order = orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok(order);
    }

    @Override
    public ResponseEntity<Long> countOrdersByStatus(Order.OrderStatus status) {
        return ResponseEntity.ok(orderService.countOrdersByStatus(status));
    }

    @Override
    public ResponseEntity<BigDecimal> getTotalOrderValue(LocalDate startDate, LocalDate endDate) {
        return ResponseEntity.ok(orderService.getTotalOrderValue(startDate, endDate));
    }

    @Override
    public ResponseEntity<Void> deleteOrder(Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
