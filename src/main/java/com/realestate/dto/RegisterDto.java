package com.realestate.dto;

import com.realestate.entity.UserRole;

/**
 * DTO для регистрации нового пользователя.
 */
public class RegisterDto {

    private String email;
    private String password;
    private String fullName;
    private String phone;
    private UserRole role;

    public RegisterDto() {}

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
}
