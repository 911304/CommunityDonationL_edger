package com.givetrack.model;

public enum AllocationStatus {
    PENDING,
    ALLOCATED,
    FULFILLED,
    CANCELLED;

    public static AllocationStatus fromString(String statusStr) {
        if (statusStr == null) return null;
        try {
            return AllocationStatus.valueOf(statusStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
