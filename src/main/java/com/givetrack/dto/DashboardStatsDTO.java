package com.givetrack.dto;

import java.math.BigDecimal;
import java.util.List;
import com.givetrack.model.Donation;
import com.givetrack.model.Allocation;

public class DashboardStatsDTO {
    private BigDecimal totalDonations;
    private BigDecimal totalAllocated;
    private BigDecimal remainingBalance;
    private int donorCount;
    private int beneficiaryCount;
    private int donationCount;
    private int activeAllocationCount;
    private int fulfilledAllocationCount;
    private int pendingAllocationCount;
    private int cancelledAllocationCount;
    private List<Donation> recentDonations;
    private List<Allocation> recentAllocations;

    public DashboardStatsDTO() {
        this.totalDonations = BigDecimal.ZERO;
        this.totalAllocated = BigDecimal.ZERO;
        this.remainingBalance = BigDecimal.ZERO;
    }

    public BigDecimal getTotalDonations() {
        return totalDonations;
    }

    public void setTotalDonations(BigDecimal totalDonations) {
        this.totalDonations = totalDonations;
    }

    public BigDecimal getTotalAllocated() {
        return totalAllocated;
    }

    public void setTotalAllocated(BigDecimal totalAllocated) {
        this.totalAllocated = totalAllocated;
    }

    public BigDecimal getRemainingBalance() {
        return remainingBalance;
    }

    public void setRemainingBalance(BigDecimal remainingBalance) {
        this.remainingBalance = remainingBalance;
    }

    public int getDonorCount() {
        return donorCount;
    }

    public void setDonorCount(int donorCount) {
        this.donorCount = donorCount;
    }

    public int getBeneficiaryCount() {
        return beneficiaryCount;
    }

    public void setBeneficiaryCount(int beneficiaryCount) {
        this.beneficiaryCount = beneficiaryCount;
    }

    public int getDonationCount() {
        return donationCount;
    }

    public void setDonationCount(int donationCount) {
        this.donationCount = donationCount;
    }

    public int getActiveAllocationCount() {
        return activeAllocationCount;
    }

    public void setActiveAllocationCount(int activeAllocationCount) {
        this.activeAllocationCount = activeAllocationCount;
    }

    public int getFulfilledAllocationCount() {
        return fulfilledAllocationCount;
    }

    public void setFulfilledAllocationCount(int fulfilledAllocationCount) {
        this.fulfilledAllocationCount = fulfilledAllocationCount;
    }

    public int getPendingAllocationCount() {
        return pendingAllocationCount;
    }

    public void setPendingAllocationCount(int pendingAllocationCount) {
        this.pendingAllocationCount = pendingAllocationCount;
    }

    public int getCancelledAllocationCount() {
        return cancelledAllocationCount;
    }

    public void setCancelledAllocationCount(int cancelledAllocationCount) {
        this.cancelledAllocationCount = cancelledAllocationCount;
    }

    public List<Donation> getRecentDonations() {
        return recentDonations;
    }

    public void setRecentDonations(List<Donation> recentDonations) {
        this.recentDonations = recentDonations;
    }

    public List<Allocation> getRecentAllocations() {
        return recentAllocations;
    }

    public void setRecentAllocations(List<Allocation> recentAllocations) {
        this.recentAllocations = recentAllocations;
    }
}
