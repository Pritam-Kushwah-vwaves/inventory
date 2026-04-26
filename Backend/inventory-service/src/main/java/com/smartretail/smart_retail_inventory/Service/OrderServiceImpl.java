package com.smartretail.smart_retail_inventory.Service;

import com.smartretail.smart_retail_inventory.Model.Location;
import com.smartretail.smart_retail_inventory.Model.Order;
import com.smartretail.smart_retail_inventory.Model.OrderItem;
import com.smartretail.smart_retail_inventory.Model.Product;
import com.smartretail.smart_retail_inventory.Model.Supplier;
import com.smartretail.smart_retail_inventory.ExceptionHandling.DuplicateResourceException;
import com.smartretail.smart_retail_inventory.ExceptionHandling.ResourceNotFoundException;
import com.smartretail.smart_retail_inventory.Repository.LocationRepository;
import com.smartretail.smart_retail_inventory.Repository.OrderRepository;
import com.smartretail.smart_retail_inventory.Repository.ProductRepository;
import com.smartretail.smart_retail_inventory.Repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service implementation for Order operations.
 * Receiving a purchase order adds stock at the order's destination location (or configured default).
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final LocationRepository locationRepository;
    private final InventoryService inventoryService;

    @Value("${app.procurement.default-receive-location-id:}")
    private String defaultReceiveLocationIdRaw;

    @Value("${app.procurement.order-number-prefix:ORD}")
    private String orderNumberPrefix;

    @Value("${app.procurement.order-number-width:3}")
    private int orderNumberWidth;

    @Override
    public Order createOrder(Order order) {
        String requestedNumber = normalizeClientOrderNumber(order.getOrderNumber());
        if (StringUtils.hasText(requestedNumber)) {
            if (orderNumberExists(requestedNumber)) {
                throw new DuplicateResourceException(
                        "Order with number " + Objects.toString(requestedNumber, "") + " already exists");
            }
            order.setOrderNumber(requestedNumber);
        } else {
            order.setOrderNumber(null);
        }

        log.info("Creating order (supplier id: {}, client order # {})",
                order.getSupplier() != null ? order.getSupplier().getId() : null,
                StringUtils.hasText(requestedNumber) ? requestedNumber : "(auto)");

        Supplier supplier = supplierRepository.findById(order.getSupplier().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        order.setSupplier(supplier);
        if (order.getOrderStatus() == null) {
            order.setOrderStatus(Order.OrderStatus.PENDING);
        }
        resolveDestinationLocation(order);
        List<OrderItem> incomingItems = order.getOrderItems() != null ? new ArrayList<>(order.getOrderItems()) : List.of();
        order.setOrderItems(new HashSet<>());
        if (order.getShippingCost() == null) order.setShippingCost(BigDecimal.ZERO);
        if (order.getTaxAmount() == null) order.setTaxAmount(BigDecimal.ZERO);
        if (order.getDiscountAmount() == null) order.setDiscountAmount(BigDecimal.ZERO);

        for (OrderItem item : incomingItems) {
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + item.getProduct().getId()));
            item.setProduct(product);
            item.setOrder(order);
            item.setQuantityReceived(0);
            if (item.getDiscountPercent() == null) item.setDiscountPercent(BigDecimal.ZERO);
            if (item.getDiscountAmount() == null) item.setDiscountAmount(BigDecimal.ZERO);
            item.calculateTotalPrice();
            order.addOrderItem(item);
        }
        order.calculateTotals();
        Order saved = orderRepository.save(order);
        if (!StringUtils.hasText(saved.getOrderNumber())) {
            saved.setOrderNumber(formatAutoOrderNumber(saved.getId()));
            saved = orderRepository.save(saved);
        }
        return saved;
    }

    /**
     * Uses configured prefix and zero-padded id (see app.procurement.order-number-*).
     */
    private String formatAutoOrderNumber(long id) {
        String prefix = StringUtils.hasText(orderNumberPrefix) ? orderNumberPrefix.trim() : "ORD";
        int w = orderNumberWidth > 0 && orderNumberWidth <= 12 ? orderNumberWidth : 3;
        return String.format("%s-%0" + w + "d", prefix, id);
    }

    @Override
    public Order updateOrder(Long id, Order order) {
        log.info("Updating order with ID: {}", id);
        Order existing = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));
        String incomingNumber = normalizeClientOrderNumber(order.getOrderNumber());
        if (StringUtils.hasText(incomingNumber)) {
            if (!incomingNumber.equals(existing.getOrderNumber())
                    && orderNumberExists(incomingNumber)) {
                throw new DuplicateResourceException("Order with number " + incomingNumber + " already exists");
            }
            existing.setOrderNumber(incomingNumber);
        }
        existing.setOrderDate(order.getOrderDate());
        existing.setExpectedDeliveryDate(order.getExpectedDeliveryDate());
        if (order.getOrderStatus() != null) {
            existing.setOrderStatus(order.getOrderStatus());
        }
        existing.setShippingCost(order.getShippingCost() != null ? order.getShippingCost() : BigDecimal.ZERO);
        existing.setTaxAmount(order.getTaxAmount() != null ? order.getTaxAmount() : BigDecimal.ZERO);
        existing.setDiscountAmount(order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO);
        existing.setPaymentMethod(order.getPaymentMethod());
        existing.setPaymentStatus(order.getPaymentStatus());
        existing.setInvoiceNumber(order.getInvoiceNumber());
        existing.setTrackingNumber(order.getTrackingNumber());
        existing.setNotes(order.getNotes());

        if (order.getDestinationLocation() != null && order.getDestinationLocation().getId() != null) {
            Location dest = locationRepository.findById(order.getDestinationLocation().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Destination location not found"));
            existing.setDestinationLocation(dest);
        }

        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            existing.getOrderItems().clear();
            for (OrderItem item : new ArrayList<>(order.getOrderItems())) {
                Product product = productRepository.findById(item.getProduct().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + item.getProduct().getId()));
                item.setProduct(product);
                item.setOrder(existing);
                if (item.getQuantityReceived() == null) item.setQuantityReceived(0);
                if (item.getDiscountPercent() == null) item.setDiscountPercent(BigDecimal.ZERO);
                if (item.getDiscountAmount() == null) item.setDiscountAmount(BigDecimal.ZERO);
                item.calculateTotalPrice();
                existing.addOrderItem(item);
            }
        }
        existing.calculateTotals();
        return orderRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> getOrderByNumber(String orderNumber) {
        if (!StringUtils.hasText(orderNumber)) {
            return Optional.empty();
        }
        return orderRepository.findByOrderNumber(orderNumber.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersBySupplier(Long supplierId) {
        return orderRepository.findBySupplier_Id(supplierId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByOrderStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersByDateRange(LocalDate startDate, LocalDate endDate) {
        return orderRepository.findOrdersByDateRange(startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getPendingOrders() {
        return orderRepository.findPendingOrders();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOverdueOrders() {
        return orderRepository.findOverdueOrders(LocalDate.now());
    }

    @Override
    public void deleteOrder(Long id) {
        log.info("Deleting order with ID: {}", id);
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Order not found with ID: " + id);
        }
        orderRepository.deleteById(id);
    }

    @Override
    public Order receiveOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
        if (order.getOrderStatus() == Order.OrderStatus.RECEIVED) {
            log.info("Order {} already RECEIVED; not applying stock again", orderId);
            return order;
        }

        Long locationId = resolveReceiveLocationId(order);
        locationRepository.findById(locationId)
                .orElseThrow(() -> new ResourceNotFoundException("Receive location not found: " + locationId));

        for (OrderItem item : order.getOrderItems()) {
            int ordered = item.getQuantityOrdered() != null ? item.getQuantityOrdered() : 0;
            int received = item.getQuantityReceived() != null ? item.getQuantityReceived() : 0;
            int remaining = ordered - received;
            if (remaining <= 0) {
                continue;
            }
            Long productId = item.getProduct().getId();
            inventoryService.addStock(productId, locationId, remaining);
            item.setQuantityReceived(received + remaining);
        }
        order.markAsReceived();
        return orderRepository.save(order);
    }

    @Override
    public Order updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
        order.setOrderStatus(status);
        return orderRepository.save(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.countOrdersByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalOrderValue(LocalDate startDate, LocalDate endDate) {
        return orderRepository.calculateTotalOrderValue(startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByOrderNumber(String orderNumber) {
        return orderNumberExists(normalizeClientOrderNumber(orderNumber));
    }

    /**
     * Uses explicit COUNT (= match), never Spring Data {@code existsByOrderNumber(null)} which can
     * match rows whose ORDER_NUMBER is null.
     */
    private boolean orderNumberExists(String orderNumber) {
        if (!StringUtils.hasText(orderNumber)) {
            return false;
        }
        String n = orderNumber.trim();
        return orderRepository.countByOrderNumber(n) > 0;
    }

    /** Treats JSON null, blank, and literal "null"/"undefined" as missing so we auto-generate a PO number. */
    private static String normalizeClientOrderNumber(String raw) {
        if (raw == null) {
            return "";
        }
        String t = raw.trim();
        if (t.isEmpty()) {
            return "";
        }
        if ("null".equalsIgnoreCase(t) || "undefined".equalsIgnoreCase(t)) {
            return "";
        }
        return t;
    }

    private void resolveDestinationLocation(Order order) {
        if (order.getDestinationLocation() == null || order.getDestinationLocation().getId() == null) {
            order.setDestinationLocation(null);
            return;
        }
        Location dest = locationRepository.findById(order.getDestinationLocation().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Destination location not found"));
        order.setDestinationLocation(dest);
    }

    private Long resolveReceiveLocationId(Order order) {
        if (order.getDestinationLocation() != null && order.getDestinationLocation().getId() != null) {
            return order.getDestinationLocation().getId();
        }
        Long fallback = parseDefaultReceiveLocationId();
        if (fallback != null) {
            return fallback;
        }
        throw new ResourceNotFoundException(
                "Set destination location on the purchase order or configure app.procurement.default-receive-location-id in application.properties");
    }

    private Long parseDefaultReceiveLocationId() {
        if (defaultReceiveLocationIdRaw == null || defaultReceiveLocationIdRaw.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(defaultReceiveLocationIdRaw.trim());
        } catch (NumberFormatException e) {
            throw new ResourceNotFoundException("Invalid app.procurement.default-receive-location-id: " + defaultReceiveLocationIdRaw);
        }
    }
}
