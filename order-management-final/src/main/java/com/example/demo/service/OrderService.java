package com.example.demo.service;

import com.example.demo.exception.InvalidOrderException;
import com.example.demo.exception.OrderNotFoundException;
import com.example.demo.model.Order;
import com.example.demo.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OrderService {

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "NEW", "PENDING", "PAID", "SHIPPED", "DELIVERED", "CANCELLED"
    );

    public static final Map<String, Double> PRODUCT_CATALOG = Map.of(
            "Oversized Hoodie", 4500.0,
            "Puffer Jacket", 8200.5,
            "Wide-Leg Cargo Pants", 3200.0,
            "Minimalist Tote Bag", 950.0,
            "Graphic Crewneck", 3900.0,
            "Knit Beanie", 1200.0
    );

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    public Map<String, Double> getCatalog() {
        return PRODUCT_CATALOG;
    }

    public Order create(Order order) {
        if (order.getCustomerName() == null || order.getCustomerName().isBlank()) {
            throw new InvalidOrderException("Customer name is required");
        }
        if (order.getProductName() == null || order.getProductName().isBlank()) {
            throw new InvalidOrderException("Product name is required");
        }

        // Price is automatically resolved from the store catalog on the backend
        Double catalogPrice = PRODUCT_CATALOG.get(order.getProductName());
        if (catalogPrice != null) {
            order.setTotalAmount(catalogPrice);
        } else if (order.getTotalAmount() == null || order.getTotalAmount() <= 0) {
            throw new InvalidOrderException("Unknown product and no valid price provided");
        }

        if (order.getStatus() == null || order.getStatus().isBlank()) {
            order.setStatus("NEW");
        } else {
            order.setStatus(normalizeStatus(order.getStatus()));
        }
        return orderRepository.save(order);
    }

    public Order update(Long id, Order order) {
        getById(id);
        if (order.getCustomerName() == null || order.getCustomerName().isBlank()) {
            throw new InvalidOrderException("Customer name is required");
        }
        if (order.getProductName() == null || order.getProductName().isBlank()) {
            throw new InvalidOrderException("Product name is required");
        }
        Double catalogPrice = PRODUCT_CATALOG.get(order.getProductName());
        if (catalogPrice != null) {
            order.setTotalAmount(catalogPrice);
        } else if (order.getTotalAmount() == null || order.getTotalAmount() <= 0) {
            throw new InvalidOrderException("Total amount must be greater than 0");
        }
        order.setStatus(normalizeStatus(order.getStatus()));
        orderRepository.update(id, order);
        order.setId(id);
        return order;
    }

    public Order updateStatus(Long id, String status) {
        getById(id);
        String normalized = normalizeStatus(status);
        orderRepository.updateStatus(id, normalized);
        return getById(id);
    }

    public void delete(Long id) {
        int rows = orderRepository.deleteById(id);
        if (rows == 0) {
            throw new OrderNotFoundException(id);
        }
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new InvalidOrderException("Status is required");
        }
        String upper = status.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(upper)) {
            throw new InvalidOrderException("Invalid status: " + status + ". Allowed: " + ALLOWED_STATUSES);
        }
        return upper;
    }
}
