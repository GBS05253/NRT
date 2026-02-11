package com.training.jaxrs.models;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * User model class for demonstration purposes.
 */
@ApiModel(description = "User entity representing a person in the system")
public class User {
    
    @ApiModelProperty(value = "Unique identifier of the user", example = "1")
    private Long id;
    
    @ApiModelProperty(value = "Full name of the user", example = "John Doe", required = true)
    private String name;
    
    @ApiModelProperty(value = "Email address of the user", example = "john@example.com", required = true)
    private String email;
    
    @ApiModelProperty(value = "Department the user belongs to", example = "Engineering")
    private String department;

    // Default constructor (required for JSON serialization)
    public User() {}

    public User(Long id, String name, String email, String department) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", name='" + name + "', email='" + email + "', department='" + department + "'}";
    }
}
