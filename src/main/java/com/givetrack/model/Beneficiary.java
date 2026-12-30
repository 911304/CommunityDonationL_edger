package com.givetrack.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Beneficiary {
    private int beneficiaryId;
    private String beneficiaryName;
    private String phone;
    private String address;
    private String requirementDetails;
    private Timestamp createdAt;

    // Aggregated / helper fields
    private BigDecimal totalAllocated;
    private int allocationCount;

    public Beneficiary() {}

    public Beneficiary(int beneficiaryId, String beneficiaryName, String phone, String address, String requirementDetails, Timestamp createdAt) {
        this.beneficiaryId = beneficiaryId;
        this.beneficiaryName = beneficiaryName;
        this.phone = phone;
        this.address = address;
        this.requirementDetails = requirementDetails;
        this.createdAt = createdAt;
    }

    public int getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(int beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public String getBeneficiaryName() {
        return beneficiaryName;
    }

    public void setBeneficiaryName(String beneficiaryName) {
        this.beneficiaryName = beneficiaryName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRequirementDetails() {
        return requirementDetails;
    }

    public void setRequirementDetails(String requirementDetails) {
        this.requirementDetails = requirementDetails;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public BigDecimal getTotalAllocated() {
        return totalAllocated;
    }

    public void setTotalAllocated(BigDecimal totalAllocated) {
        this.totalAllocated = totalAllocated;
    }

    public int getAllocationCount() {
        return allocationCount;
    }

    public void setAllocationCount(int allocationCount) {
        this.allocationCount = allocationCount;
    }
}
