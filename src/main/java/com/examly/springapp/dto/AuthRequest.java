package com.examly.springapp.dto;

import com.examly.springapp.model.Role;

public class AuthRequest {
    private String username; // username or email for login (client sends it in "username")
    private String email;
    private String fullName;
    private String phone;
    private String password;
    private Role role; // used for register

    public AuthRequest() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
