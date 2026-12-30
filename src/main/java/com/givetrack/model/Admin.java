package com.givetrack.model;

import java.sql.Timestamp;

public class Admin {
    private int adminId;
    private String adminName;
    private String email;
    private String passwordHash;
    private Timestamp createdAt;

    public Admin() {}

    public Admin(int adminId, String adminName, String email, String passwordHash, Timestamp createdAt) {
        this.adminId = adminId;
        this.adminName = adminName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
