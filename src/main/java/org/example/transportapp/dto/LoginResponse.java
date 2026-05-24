package org.example.transportapp.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private Long id;
    private String email;
    private String fullName;
    private String role;
    private String token;
    private String message;
    private boolean success;

    public LoginResponse() {
        this.success = false;
    }

    // Getters et Setters manuels (au cas où Lombok ne fonctionne pas)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
}