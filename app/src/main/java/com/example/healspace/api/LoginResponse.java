package com.example.healspace.api;

public class LoginResponse {
    private boolean success;
    private String message;
    private String user_id;
    private String username;
    private String role;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getUserId() { return user_id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
}