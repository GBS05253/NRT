package com.training.jaxrs.models;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * Address model - used to demonstrate Sub-Resource Locators.
 */
@ApiModel(description = "Address information for a user")
public class Address {
    
    @ApiModelProperty(value = "Unique address identifier", example = "1")
    private Long id;
    
    @ApiModelProperty(value = "Address type", example = "HOME", allowableValues = "HOME, OFFICE, OTHER")
    private String type; // HOME, OFFICE, etc.
    
    @ApiModelProperty(value = "Street address", example = "123 Main St")
    private String street;
    
    @ApiModelProperty(value = "City", example = "New York")
    private String city;
    
    @ApiModelProperty(value = "State", example = "NY")
    private String state;
    
    @ApiModelProperty(value = "ZIP code", example = "10001")
    private String zipCode;

    public Address() {}

    public Address(Long id, String type, String street, String city, String state, String zipCode) {
        this.id = id;
        this.type = type;
        this.street = street;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }
}
