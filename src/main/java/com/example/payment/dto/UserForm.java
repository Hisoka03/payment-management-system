package com.example.payment.dto;

import com.example.payment.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserForm {

    private Long id;

    @NotBlank(message = "The username is required")
    @Size(min = 3, max = 50, message = "Between 3 and 50 characters")
    @Pattern(regexp = "[a-zA-Z0-9._-]+", message = "Only letters, numbers, dot, dash and underscore")
    private String username;

    @NotBlank(message = "The full name is required")
    @Size(max = 100, message = "Maximum 100 characters")
    private String fullName;

    @Email(message = "The email is not valid")
    @Size(max = 100, message = "Maximum 100 characters")
    private String email;

    // required for a new user, optional when editing (empty = keep the old password)
    private String password;

    @NotNull(message = "Please choose a role")
    private Role role;

    private boolean active = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
