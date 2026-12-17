
package com.codeb.ims.dto;

public class LoginResponse {

    private String message;
    private Integer userId;
    private String fullName;
    private String email;
    private String role;

    public LoginResponse(
            String message,
            Integer userId,
            String fullName,
            String email,
            String role) {

        this.message = message;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public String getMessage() {
        return message;
    }

    public Integer getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }
}
