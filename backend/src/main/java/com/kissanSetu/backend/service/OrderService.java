
package com.kissanSetu.backend.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kissanSetu.backend.dto.OrderRequest;
import com.kissanSetu.backend.entity.Customer;
import com.kissanSetu.backend.entity.CustomerOrder;
import com.kissanSetu.backend.entity.OrderItem;
import com.kissanSetu.backend.entity.Product;
import com.kissanSetu.backend.repository.CustomerOrderRepository;
import com.kissanSetu.backend.repository.CustomerRepository;
import com.kissanSetu.backend.repository.OrderItemRepository;
import com.kissanSetu.backend.repository.ProductRepository;

@Service
public class OrderService {

    private static final String PLACED = "PLACED";
    private static final String ACCEPTED = "ACCEPTED";
    private static final String REJECTED = "REJECTED";
    private static final String PARTIALLY_PROCESSED =
            "PARTIALLY_PROCESSED";

    private final CustomerOrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderService(
            CustomerOrderRepository orderRepository,
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            OrderItemRepository orderItemRepository) {

        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional
    public CustomerOrder placeOrder(
            Long customerId,
            List<OrderRequest.OrderItemRequest> requestedItems,
            String deliveryAddress) {

        validateOrderRequest(
                customerId, requestedItems, deliveryAddress);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));

        CustomerOrder order = createCustomerOrder(
                customer, deliveryAddress);

        double totalAmount = 0.0;

        for (OrderRequest.OrderItemRequest requestedItem : requestedItems) {

            OrderItem orderItem = createOrderItem(order, requestedItem);

            totalAmount += orderItem.getPrice()
                    * orderItem.getQuantity();
        }

        validateTotalAmount(totalAmount);
        order.setTotalAmount(totalAmount);

        return orderRepository.save(order);
    }

    private void validateOrderRequest(
            Long customerId,
            List<OrderRequest.OrderItemRequest> requestedItems,
            String deliveryAddress) {

        if (customerId == null) {
            throw new IllegalArgumentException(
                    "Customer ID is required");
        }

        if (requestedItems == null || requestedItems.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cart cannot be empty");
        }

        if (deliveryAddress == null || deliveryAddress.isBlank()) {
            throw new IllegalArgumentException(
                    "Delivery address is required");
        }
    }

    private CustomerOrder createCustomerOrder(
            Customer customer,
            String deliveryAddress) {

        CustomerOrder order = new CustomerOrder();
        order.setCustomer(customer);
        order.setOrderDate(
                LocalDateTime.now(ZoneId.of("Asia/Kolkata")));
        order.setDeliveryAddress(deliveryAddress.trim());
        order.setStatus(PLACED);

        return order;
    }

    private OrderItem createOrderItem(
            CustomerOrder order,
            OrderRequest.OrderItemRequest requestedItem) {

        validateRequestedItem(requestedItem);

        int quantity = requestedItem.getQuantity();

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        Long productId = requestedItem.getProduct().getId();
        Product product = findProduct(productId);

        validateProductStock(product, quantity);

        double price = product.getPrice();
        validateProductPrice(price);

        updateProductStock(product, quantity);

        OrderItem orderItem = new OrderItem();
        orderItem.setCustomerOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(quantity);
        orderItem.setPrice(price);
        orderItem.setStatus(PLACED);

        order.getItems().add(orderItem);

        return orderItem;
    }

    private void validateRequestedItem(
            OrderRequest.OrderItemRequest requestedItem) {

        if (requestedItem == null
                || requestedItem.getProduct() == null
                || requestedItem.getProduct().getId() == null) {

            throw new IllegalArgumentException("Invalid product");
        }
    }

    private Product findProduct(Long productId) {

        return productRepository.findByIdForUpdate(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found"));
    }

    private void validateProductStock(
            Product product, int quantity) {

        if (product.isSold()
                || product.getAvailableQuantity() < quantity) {

            throw new IllegalArgumentException(
                    "Insufficient stock for " + product.getName());
        }
    }

    private void validateProductPrice(double price) {

        if (!Double.isFinite(price) || price <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product price");
        }
    }

    private void updateProductStock(
            Product product, int quantity) {

        double remainingQuantity =
                product.getAvailableQuantity() - quantity;

        product.setAvailableQuantity(remainingQuantity);

        if (remainingQuantity <= 0) {
            product.setAvailableQuantity(0);
            product.setSold(true);
        }

        productRepository.save(product);
    }

    private void validateTotalAmount(double totalAmount) {

        if (!Double.isFinite(totalAmount) || totalAmount <= 0) {
            throw new IllegalArgumentException(
                    "Invalid order total");
        }
    }

    public List<CustomerOrder> getCustomerOrders(Long customerId) {

        if (customerId == null) {
            throw new IllegalArgumentException(
                    "Customer ID is required");
        }

        if (!customerRepository.existsById(customerId)) {
            throw new IllegalArgumentException(
                    "Customer not found");
        }

        return orderRepository
                .findByCustomerIdOrderByOrderDateDesc(customerId);
    }

    public List<OrderItem> getFarmerOrders(String farmerName) {

        if (farmerName == null || farmerName.isBlank()) {
            throw new IllegalArgumentException(
                    "Farmer name is required");
        }

        return orderItemRepository
                .findByProductFarmerNameIgnoreCase(farmerName.trim());
    }

    @Transactional
    public void updateFarmerOrderStatus(
            Long itemId,
            String farmerName,
            String status) {

        validateStatusRequest(itemId, farmerName, status);

        String updatedStatus = status.trim().toUpperCase(Locale.ROOT);

        OrderItem item = orderItemRepository.findById(itemId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order item not found"));

        validateFarmerOwnership(item, farmerName);
        validateItemIsPending(item);

        if (REJECTED.equals(updatedStatus)) {
            restoreProductStock(
                    item.getProduct(), item.getQuantity());
        }

        item.setStatus(updatedStatus);
        orderItemRepository.save(item);

        updateParentOrderStatus(item.getCustomerOrder());
    }

    private void validateStatusRequest(
            Long itemId,
            String farmerName,
            String status) {

        if (itemId == null) {
            throw new IllegalArgumentException(
                    "Order item ID is required");
        }

        if (farmerName == null || farmerName.isBlank()) {
            throw new IllegalArgumentException(
                    "Farmer name is required");
        }

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "Order status is required");
        }

        String normalizedStatus = status.trim().toUpperCase(Locale.ROOT);

        if (!ACCEPTED.equals(normalizedStatus)
                && !REJECTED.equals(normalizedStatus)) {

            throw new IllegalArgumentException(
                    "Invalid order status");
        }
    }

    private void validateFarmerOwnership(
            OrderItem item,
            String farmerName) {

        Product product = item.getProduct();

        if (product == null
                || product.getFarmerName() == null
                || !product.getFarmerName()
                        .equalsIgnoreCase(farmerName.trim())) {

            throw new IllegalArgumentException(
                    "This order does not belong to this farmer");
        }
    }

    private void validateItemIsPending(OrderItem item) {

        if (!PLACED.equalsIgnoreCase(item.getStatus())) {
            throw new IllegalArgumentException(
                    "This order has already been processed");
        }
    }

    private void restoreProductStock(
            Product product, int quantity) {

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product not found");
        }

        product.setAvailableQuantity(
                product.getAvailableQuantity() + quantity);

        product.setSold(false);

        productRepository.save(product);
    }

    private void updateParentOrderStatus(CustomerOrder order) {

        if (order == null || order.getItems() == null
                || order.getItems().isEmpty()) {
            return;
        }

        boolean allAccepted = true;
        boolean allRejected = true;
        boolean anyProcessed = false;

        for (OrderItem item : order.getItems()) {

            String itemStatus = item.getStatus();

            if (!ACCEPTED.equalsIgnoreCase(itemStatus)) {
                allAccepted = false;
            }

            if (!REJECTED.equalsIgnoreCase(itemStatus)) {
                allRejected = false;
            }

            if (ACCEPTED.equalsIgnoreCase(itemStatus)
                    || REJECTED.equalsIgnoreCase(itemStatus)) {
                anyProcessed = true;
            }
        }

        if (allAccepted) {
            order.setStatus(ACCEPTED);
        } else if (allRejected) {
            order.setStatus(REJECTED);
        } else if (anyProcessed) {
            order.setStatus(PARTIALLY_PROCESSED);
        } else {
            order.setStatus(PLACED);
        }

        orderRepository.save(order);
    }
}
