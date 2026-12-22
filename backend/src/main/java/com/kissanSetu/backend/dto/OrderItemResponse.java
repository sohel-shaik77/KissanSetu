
package com.kissanSetu.backend.dto;

import java.time.LocalDateTime;

import com.kissanSetu.backend.entity.OrderItem;

public class OrderItemResponse {

    private final Long itemId;
    private final Long orderId;
    private final String productName;
    private final int quantity;
    private final double price;
    private final String status;
    private final String deliveryAddress;
    private final LocalDateTime orderDate;

    public OrderItemResponse(OrderItem item) {

        if (item == null) {
            throw new IllegalArgumentException(
                    "Order item cannot be null");
        }

        this.itemId = item.getId();
        this.quantity = item.getQuantity();
        this.price = item.getPrice();
        this.status = item.getStatus();

        if (item.getProduct() == null) {
            this.productName = "Unknown product";
        } else {
            this.productName = item.getProduct().getName();
        }

        if (item.getCustomerOrder() == null) {
            this.orderId = null;
            this.deliveryAddress = null;
            this.orderDate = null;
        } else {
            this.orderId = item.getCustomerOrder().getId();
            this.deliveryAddress =
                    item.getCustomerOrder().getDeliveryAddress();
            this.orderDate =
                    item.getCustomerOrder().getOrderDate();
        }
    }

    public Long getItemId() {
        return itemId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public String getStatus() {
        return status;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }
}
