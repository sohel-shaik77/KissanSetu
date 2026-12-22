
package com.kissanSetu.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "customer")
public class Customer extends BaseUser {

    @NotBlank(message = "Delivery location is required")
    @Size(max = 255, message = "Delivery location cannot exceed 255 characters")
    private String deliveryLocation;

    public Customer() {
        // Required by JPA
    }

    public String getDeliveryLocation() {
        return deliveryLocation;
    }

    public void setDeliveryLocation(String deliveryLocation) {
        this.deliveryLocation = deliveryLocation;
    }
}
