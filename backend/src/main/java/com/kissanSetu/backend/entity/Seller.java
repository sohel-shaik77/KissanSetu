
package com.kissanSetu.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "seller")
public class Seller extends BaseUser {

    @NotBlank(message = "Farm name is required")
    @Size(max = 150, message = "Farm name cannot exceed 150 characters")
    private String farmName;

    @NotBlank(message = "Farm location is required")
    @Size(max = 255, message = "Farm location cannot exceed 255 characters")
    private String farmLocation;

    public Seller() {
        // Required by JPA
    }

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
