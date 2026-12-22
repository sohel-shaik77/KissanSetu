
package com.kissanSetu.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class CustomerRegistrationRequest extends RegistrationRequestBase {

    @NotBlank(message = "Delivery location is required")
    private String deliveryLocation;

    public String getDeliveryLocation() {
        return deliveryLocation;
    }

    public void setDeliveryLocation(String deliveryLocation) {
        this.deliveryLocation = deliveryLocation;
    }
}
