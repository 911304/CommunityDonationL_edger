package com.givetrack.model;

public enum Role {
    ADMIN,
    DONATION_MANAGER,
    ALLOCATION_MANAGER,
    VIEWER;

    public static Role fromString(String roleStr) {
        if (roleStr == null) return null;
        try {
            return Role.valueOf(roleStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
