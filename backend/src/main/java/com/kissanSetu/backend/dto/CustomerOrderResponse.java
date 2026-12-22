
package com.kissanSetu.backend.dto;

import java.util.List;

import com.kissanSetu.backend.entity.CustomerOrder;
import com.kissanSetu.backend.entity.OrderItem;
import com.kissanSetu.backend.entity.Product;

public class CustomerOrderResponse {

    private final Long id;
    private final String orderDate;
    private final Double totalAmount;
    private final String deliveryAddress;
    private final String status;
    private final CustomerInfo customer;
    private final List<OrderItemInfo> items;

    public CustomerOrderResponse(CustomerOrder order) {
        this.id = order.getId();
        this.orderDate = order.getOrderDate() == null
                ? null : order.getOrderDate().toString();
        this.totalAmount = order.getTotalAmount();
        this.deliveryAddress = order.getDeliveryAddress();
        this.status = order.getStatus();

        this.customer = order.getCustomer() == null
                ? null
                : new CustomerInfo(
                        order.getCustomer().getId(),
                        order.getCustomer().getFullName(),
                        order.getCustomer().getEmail()
                );

        this.items = order.getItems() == null
                ? List.of()
                : order.getItems().stream()
                        .map(OrderItemInfo::new)
                        .toList();
    }

    public Long getId() {
        return id;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getStatus() {
        return status;
    }

    public CustomerInfo getCustomer() {
        return customer;
    }

    public List<OrderItemInfo> getItems() {
        return items;
    }

    public static class CustomerInfo {

        private final Long id;
        private final String fullName;
        private final String email;

        public CustomerInfo(Long id, String fullName, String email) {
            this.id = id;
            this.fullName = fullName;
            this.email = email;
        }

        public Long getId() {
            return id;
        }

        public String getFullName() {
            return fullName;
        }

        public String getEmail() {
            return email;
        }
    }

    public static class OrderItemInfo {

        private final Long id;
        private final ProductInfo product;
        private final int quantity;
        private final Double price;
        private final String status;

        public OrderItemInfo(OrderItem item) {
            this.id = item.getId();
            this.quantity = item.getQuantity();
            this.price = item.getPrice();
            this.status = item.getStatus();

            this.product = item.getProduct() == null
                    ? null
                    : new ProductInfo(item.getProduct());
        }

        public Long getId() {
            return id;
        }

        public ProductInfo getProduct() {
            return product;
        }

        public int getQuantity() {
            return quantity;
        }

        public Double getPrice() {
            return price;
        }

        public String getStatus() {
            return status;
        }
    }

    public static class ProductInfo {

        private final Long id;
        private final String name;
        private final String category;
        private final Double price;
        private final String unit;
        private final String imageUrl;
        private final String farmerName;
        private final String location;

        public ProductInfo(Product product) {
            this.id = product.getId();
            this.name = product.getName();
            this.category = product.getCategory();
            this.price = product.getPrice();
            this.unit = product.getUnit();
            this.imageUrl = product.getImageUrl();
            this.farmerName = product.getFarmerName();
            this.location = product.getLocation();
        }

        public Long getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getCategory() {
            return category;
        }

        public Double getPrice() {
            return price;
        }

        public String getUnit() {
            return unit;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public String getFarmerName() {
            return farmerName;
        }

        public String getLocation() {
            return location;
        }
    }
}
