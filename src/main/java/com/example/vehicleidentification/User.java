package com.example.vehicleidentification;

public class User {
    private int id;
    private String email;
    private String role;
    private String fullName;
    private boolean isBlocked;  // NEW FIELD

    public User(int id, String email, String role, String fullName, boolean isBlocked) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.fullName = fullName;
        this.isBlocked = isBlocked;
    }

    // Getters
    public int getId() { return id; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getFullName() { return fullName; }
    public boolean isBlocked() { return isBlocked; }  // NEW

    // Setter
    public void setBlocked(boolean blocked) { isBlocked = blocked; }  // NEW
}