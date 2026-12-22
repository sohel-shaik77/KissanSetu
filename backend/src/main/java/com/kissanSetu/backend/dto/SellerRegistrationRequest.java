
package com.kissanSetu.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class SellerRegistrationRequest extends RegistrationRequestBase {

    @NotBlank(message = "Farm name is required")
    private String farmName;

    @NotBlank(message = "Farm location is required")
    private String farmLocation;

    public String getFarmName() {
        return farmName;
    }

    public void setFarmName(String farmName) {
        this.farmName = farmName;
    }

    public String getFarmLocation() {
        return farmLocation;
    }

    public void setFarmLocation(String farmLocation) {
        this.farmLocation = farmLocation;
    }
}
