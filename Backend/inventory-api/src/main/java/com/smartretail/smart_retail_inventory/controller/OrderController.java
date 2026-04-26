package com.smartretail.smart_retail_inventory.controller;

import com.smartretail.smart_retail_inventory.Model.Order;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface OrderController {

    @PostMapping
    @Operation(summary = "Create a new order")
    ResponseEntity<Order> createOrder(@Valid @RequestBody Order order);

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing order")
    ResponseEntity<Order> updateOrder(@PathVariable Long id,
                                      @Valid @RequestBody Order order);

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    ResponseEntity<Order> getOrderById(@PathVariable Long id);

    @GetMapping("/number/{orderNumber}")
    @Operation(summary = "Get order by order number")
    ResponseEntity<Order> getOrderByNumber(@PathVariable String orderNumber);

    @GetMapping
    @Operation(summary = "Get all orders")
    ResponseEntity<List<Order>> getAllOrders();

    @GetMapping("/supplier/{supplierId}")
    @Operation(summary = "Get orders by supplier")
    ResponseEntity<List<Order>> getOrdersBySupplier(@PathVariable Long supplierId);

    @GetMapping("/status/{status}")
    @Operation(summary = "Get orders by status")
    ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable Order.OrderStatus status);

    @GetMapping("/date-range")
    @Operation(summary = "Get orders by date range")
    ResponseEntity<List<Order>> getOrdersByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate);

    @GetMapping("/pending")
    @Operation(summary = "Get pending orders")
    ResponseEntity<List<Order>> getPendingOrders();

    @GetMapping("/overdue")
    @Operation(summary = "Get overdue orders")
    ResponseEntity<List<Order>> getOverdueOrders();

    @PatchMapping("/{id}/receive")
    @Operation(summary = "Mark order as received")
    ResponseEntity<Order> receiveOrder(@PathVariable Long id);

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update order status")
    ResponseEntity<Order> updateOrderStatus(@PathVariable Long id,
                                            @RequestParam Order.OrderStatus status);

    @GetMapping("/count")
    @Operation(summary = "Count orders by status")
    ResponseEntity<Long> countOrdersByStatus(@RequestParam Order.OrderStatus status);

    @GetMapping("/total-value")
    @Operation(summary = "Get total order value for date range")
    ResponseEntity<BigDecimal> getTotalOrderValue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate);

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an order")
    ResponseEntity<Void> deleteOrder(@PathVariable Long id);

}
