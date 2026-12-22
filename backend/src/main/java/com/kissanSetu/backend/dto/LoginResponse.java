
package com.kissanSetu.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginResponse {

    private final String message;
    private final Long id;
    private final String fullName;
    private final String email;
    private final String deliveryLocation;
    private final String farmName;
    private final String farmLocation;

    public LoginResponse(
            String message,
            Long id,
            String fullName,
            String email,
            String deliveryLocation,
            String farmName,
            String farmLocation) {

        this.message = message;
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.deliveryLocation = deliveryLocation;
        this.farmName = farmName;
        this.farmLocation = farmLocation;
    }

    public String getMessage() {
        return message;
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

    public String getDeliveryLocation() {
        return deliveryLocation;
    }

    public String getFarmName() {
        return farmName;
    }

    public String getFarmLocation() {
        return farmLocation;
    }
}
