package com.chokri.model.user;

public class User {

    private String id;
    private String fullName;
    private UserRole role;

    public User() {}

    public User(String id, String fullName, UserRole role) {
        this.id = id;
        this.fullName = fullName;
        this.role = role;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }
}
