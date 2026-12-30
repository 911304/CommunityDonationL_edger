package com.givetrack.dao;

import java.math.BigDecimal;
import java.sql.*;
import com.givetrack.dto.DashboardStatsDTO;
import com.givetrack.util.DBConnection;

public class DashboardDAO {

    private final DonationDAO donationDAO = new DonationDAO();
    private final AllocationDAO allocationDAO = new AllocationDAO();

    public DashboardStatsDTO getStats() throws SQLException {
        DashboardStatsDTO stats = new DashboardStatsDTO();

        try (Connection conn = DBConnection.getConnection()) {
            // 1. Total donations
            try (PreparedStatement ps = conn.prepareStatement("SELECT COALESCE(SUM(amount), 0), COUNT(*) FROM donation");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalDonations(rs.getBigDecimal(1));
                    stats.setDonationCount(rs.getInt(2));
                }
            }

            // 2. Total allocated (excluding CANCELLED)
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COALESCE(SUM(amount), 0) FROM allocation WHERE status <> 'CANCELLED'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalAllocated(rs.getBigDecimal(1));
                }
            }

            // 3. Remaining balance = total donations - total allocated
            BigDecimal remaining = stats.getTotalDonations().subtract(stats.getTotalAllocated());
            stats.setRemainingBalance(remaining.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remaining);

            // 4. Donor count
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM donor");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setDonorCount(rs.getInt(1));
                }
            }

            // 5. Beneficiary count
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM beneficiary");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setBeneficiaryCount(rs.getInt(1));
                }
            }

            // 6. Allocation breakdown by status
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT status, COUNT(*) FROM allocation GROUP BY status");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString(1);
                    int count = rs.getInt(2);
                    if ("ALLOCATED".equalsIgnoreCase(status)) {
                        stats.setActiveAllocationCount(count);
                    } else if ("FULFILLED".equalsIgnoreCase(status)) {
                        stats.setFulfilledAllocationCount(count);
                    } else if ("PENDING".equalsIgnoreCase(status)) {
                        stats.setPendingAllocationCount(count);
                    } else if ("CANCELLED".equalsIgnoreCase(status)) {
                        stats.setCancelledAllocationCount(count);
                    }
                }
            }
        }

        // 7. Recent lists
        stats.setRecentDonations(donationDAO.listRecent(5));
        stats.setRecentAllocations(allocationDAO.listRecent(5));

        return stats;
    }
}
