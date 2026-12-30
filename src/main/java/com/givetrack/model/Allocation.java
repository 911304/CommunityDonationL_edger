package com.givetrack.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

public class Allocation {
    private int allocationId;
    private int donationId;
    private int beneficiaryId;
    private int adminId;
    private BigDecimal amount;
    private Date allocationDate;
    private String purpose;
    private AllocationStatus status;
    private Timestamp createdAt;

    // Joined fields
    private String beneficiaryName;
    private String donorName;
    private String adminName;
    private BigDecimal donationAmount;

    public Allocation() {}

    public Allocation(int allocationId, int donationId, int beneficiaryId, int adminId, BigDecimal amount, Date allocationDate, String purpose, AllocationStatus status, Timestamp createdAt) {
        this.allocationId = allocationId;
        this.donationId = donationId;
        this.beneficiaryId = beneficiaryId;
        this.adminId = adminId;
        this.amount = amount;
        this.allocationDate = allocationDate;
        this.purpose = purpose;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getAllocationId() {
        return allocationId;
    }

    public void setAllocationId(int allocationId) {
        this.allocationId = allocationId;
    }

    public int getDonationId() {
        return donationId;
    }

    public void setDonationId(int donationId) {
        this.donationId = donationId;
    }

    public int getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(int beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Date getAllocationDate() {
        return allocationDate;
    }

    public void setAllocationDate(Date allocationDate) {
        this.allocationDate = allocationDate;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public AllocationStatus getStatus() {
        return status;
    }

    public void setStatus(AllocationStatus status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getBeneficiaryName() {
        return beneficiaryName;
    }

    public void setBeneficiaryName(String beneficiaryName) {
        this.beneficiaryName = beneficiaryName;
    }

    public String getDonorName() {
        return donorName;
    }

    public void setDonorName(String donorName) {
        this.donorName = donorName;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public BigDecimal getDonationAmount() {
        return donationAmount;
    }

    public void setDonationAmount(BigDecimal donationAmount) {
        this.donationAmount = donationAmount;
    }
}
