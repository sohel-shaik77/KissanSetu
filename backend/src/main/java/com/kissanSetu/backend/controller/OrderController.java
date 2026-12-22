
package com.kissanSetu.backend.controller;

import com.kissanSetu.backend.dto.CustomerOrderResponse;
import com.kissanSetu.backend.dto.OrderItemResponse;
import com.kissanSetu.backend.dto.OrderRequest;
import com.kissanSetu.backend.entity.CustomerOrder;
import com.kissanSetu.backend.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173")
public class OrderController {

    private static final String MESSAGE = "message";

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Place a new customer order
    @PostMapping
    public ResponseEntity<Object> placeOrder(
            @Valid @RequestBody OrderRequest request) {

        try {
            if (request.getCustomer() == null
                    || request.getCustomer().getId() == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of(MESSAGE, "Customer ID is required"));
            }

            if (request.getItems() == null || request.getItems().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of(MESSAGE, "Order must contain at least one item"));
            }

            if (request.getDeliveryAddress() == null
                    || request.getDeliveryAddress().isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of(MESSAGE, "Delivery address is required"));
            }

            CustomerOrder savedOrder = orderService.placeOrder(
                    request.getCustomer().getId(),
                    request.getItems(),
                    request.getDeliveryAddress().trim()
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new CustomerOrderResponse(savedOrder));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of(MESSAGE, e.getMessage()));
        }
    }

    // Get all orders placed by a customer
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<CustomerOrderResponse>> getCustomerOrders(
            @PathVariable Long customerId) {

        List<CustomerOrderResponse> orders = orderService
                .getCustomerOrders(customerId)
                .stream()
                .map(CustomerOrderResponse::new)
                .toList();

        return ResponseEntity.ok(orders);
    }

    // Get orders received by a farmer
    @GetMapping("/farmer/{farmerName}")
    public ResponseEntity<List<OrderItemResponse>> getFarmerOrders(
            @PathVariable String farmerName) {

        List<OrderItemResponse> orders = orderService
                .getFarmerOrders(farmerName)
                .stream()
                .map(OrderItemResponse::new)
                .toList();

        return ResponseEntity.ok(orders);
    }

    // Update farmer order item status
    @PutMapping("/farmer/item/{itemId}/status")
    public ResponseEntity<Map<String, String>> updateFarmerOrderStatus(
            @PathVariable Long itemId,
            @RequestBody Map<String, String> request) {

        String farmerName = request.get("farmerName");
        String status = request.get("status");

        if (farmerName == null || farmerName.isBlank()
                || status == null || status.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of(MESSAGE,
                            "Farmer name and status are required"));
        }

        try {
            orderService.updateFarmerOrderStatus(
                    itemId,
                    farmerName,
                    status
            );

            return ResponseEntity.ok(
                    Map.of(MESSAGE, "Order status updated successfully")
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of(MESSAGE, e.getMessage()));
        }
    }
}
