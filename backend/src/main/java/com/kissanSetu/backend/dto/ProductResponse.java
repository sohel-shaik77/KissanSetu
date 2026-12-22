
package com.kissanSetu.backend.dto;

import com.kissanSetu.backend.entity.Product;

public class ProductResponse {

    private final Long id;
    private final String name;
    private final String category;
    private final double price;
    private final String unit;
    private final String imageUrl;
    private final String farmerName;
    private final String location;
    private final double availableQuantity;
    private final boolean sold;

    public ProductResponse(Product product) {
        this.id = product.getId();
        this.name = product.getName();
        this.category = product.getCategory();
        this.price = product.getPrice();
        this.unit = product.getUnit();
        this.imageUrl = product.getImageUrl();
        this.farmerName = product.getFarmerName();
        this.location = product.getLocation();
        this.availableQuantity = product.getAvailableQuantity();
        this.sold = product.isSold();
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

    public double getPrice() {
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

    public double getAvailableQuantity() {
        return availableQuantity;
    }

    public boolean isSold() {
        return sold;
    }
}
