package com.givetrack.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.givetrack.dao.AuditLogDAO;
import com.givetrack.model.AuditLog;
import com.givetrack.model.AllocationStatus;
import com.givetrack.util.DBConnection;

public class AllocationService {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    /**
     * Preserved original method signature for compatibility.
     * Creates a new allocation as PENDING after validating
     * donation balance, beneficiary and admin.
     *
     * Returns the generated allocation ID.
     */
    public int createAllocation(
            int donationId,
            int beneficiaryId,
            int adminId,
            BigDecimal allocationAmount,
            String purpose) throws SQLException {
        return createAllocation(donationId, beneficiaryId, adminId, allocationAmount, purpose, 1, AllocationStatus.PENDING);
    }

    /**
     * Enhanced overload supporting user tracking and custom status.
     */
    public int createAllocation(
            int donationId,
            int beneficiaryId,
            int adminId,
            BigDecimal allocationAmount,
            String purpose,
            int currentUserId,
            AllocationStatus status) throws SQLException {

        // Rule 1: Allocation must be positive.
        if (allocationAmount == null ||
                allocationAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Allocation amount must be greater than zero."
            );
        }

        if (purpose == null || purpose.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Allocation purpose is required."
            );
        }

        if (status == null) {
            status = AllocationStatus.PENDING;
        }

        String donationSql =
            "SELECT amount FROM donation " +
            "WHERE donation_id = ? FOR UPDATE";

        String totalSql =
            "SELECT COALESCE(SUM(amount), 0) AS total " +
            "FROM allocation " +
            "WHERE donation_id = ? AND status <> 'CANCELLED'";

        String beneficiarySql =
            "SELECT beneficiary_id FROM beneficiary " +
            "WHERE beneficiary_id = ?";

        String adminSql =
            "SELECT admin_id FROM admin WHERE admin_id = ?";

        String insertSql =
            "INSERT INTO allocation " +
            "(donation_id, beneficiary_id, admin_id, amount, " +
            "allocation_date, purpose, status) " +
            "VALUES (?, ?, ?, ?, CURRENT_DATE, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                BigDecimal donationAmount;

                // Rule 2: Donation must exist.
                try (PreparedStatement ps =
                         connection.prepareStatement(donationSql)) {

                    ps.setInt(1, donationId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new IllegalArgumentException(
                                "Donation does not exist."
                            );
                        }

                        donationAmount = rs.getBigDecimal("amount");
                    }
                }

                // Rule 3: Beneficiary must exist.
                try (PreparedStatement ps =
                         connection.prepareStatement(beneficiarySql)) {

                    ps.setInt(1, beneficiaryId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new IllegalArgumentException(
                                "Beneficiary does not exist."
                            );
                        }
                    }
                }

                // Rule 4: Admin must exist.
                try (PreparedStatement ps =
                         connection.prepareStatement(adminSql)) {

                    ps.setInt(1, adminId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new IllegalArgumentException(
                                "Admin does not exist."
                            );
                        }
                    }
                }

                // Rule 5: Calculate existing allocations.
                BigDecimal alreadyAllocated;

                try (PreparedStatement ps =
                         connection.prepareStatement(totalSql)) {

                    ps.setInt(1, donationId);

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        alreadyAllocated = rs.getBigDecimal("total");
                    }
                }

                // Rule 6: Calculate remaining balance.
                BigDecimal remainingBalance =
                    donationAmount.subtract(alreadyAllocated);

                // Rule 7: Prevent over-allocation.
                if (allocationAmount.compareTo(remainingBalance) > 0) {
                    throw new IllegalArgumentException(
                        "Allocation rejected! Remaining balance: Rs. " +
                        remainingBalance
                    );
                }

                // Rule 8: Insert allocation.
                int allocationId = -1;
                try (PreparedStatement ps =
                         connection.prepareStatement(
                             insertSql,
                             PreparedStatement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, donationId);
                    ps.setInt(2, beneficiaryId);
                    ps.setInt(3, adminId);
                    ps.setBigDecimal(4, allocationAmount);
                    ps.setString(5, purpose.trim());
                    ps.setString(6, status.name());

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (keys.next()) {
                            allocationId = keys.getInt(1);
                        }
                    }
                }

                if (allocationId <= 0) {
                    throw new SQLException("Failed to create allocation.");
                }

                // Audit log entry
                String auditDetails = String.format(
                        "{\"donation_id\":%d,\"beneficiary_id\":%d,\"amount\":%s,\"status\":\"%s\"}",
                        donationId, beneficiaryId, allocationAmount, status.name()
                    );
                    auditLogDAO.insert(new AuditLog(0, currentUserId, "CREATE_ALLOCATION", "allocation", allocationId, null, auditDetails, null), connection);
                connection.commit();
                return allocationId;

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;

            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    /**
     * Updates an allocation status (e.g., PENDING -> ALLOCATED -> FULFILLED, or CANCELLED)
     * with transactional audit logging.
     */
    public boolean updateStatus(int allocationId, AllocationStatus newStatus, int currentUserId) throws SQLException {
        if (newStatus == null) {
            throw new IllegalArgumentException("Status cannot be null.");
        }

        String selectSql = "SELECT status, amount, donation_id FROM allocation WHERE allocation_id = ? FOR UPDATE";
        String updateSql = "UPDATE allocation SET status = ? WHERE allocation_id = ?";

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String oldStatus;
                try (PreparedStatement ps = connection.prepareStatement(selectSql)) {
                    ps.setInt(1, allocationId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Allocation does not exist.");
                        }
                        oldStatus = rs.getString("status");
                    }
                }

                // A cancelled allocation has released its money and stays cancelled.
                if ("CANCELLED".equals(oldStatus) && newStatus != AllocationStatus.CANCELLED) {
                    throw new IllegalArgumentException(
                        "A cancelled allocation cannot be reactivated. Create a new one.");
                }

                try (PreparedStatement ps = connection.prepareStatement(updateSql)) {
                    ps.setString(1, newStatus.name());
                    ps.setInt(2, allocationId);
                    ps.executeUpdate();
                }

                // Log status change in the same transaction
                String oldVal = String.format("{\"status\":\"%s\"}", oldStatus);
                String newVal = String.format("{\"status\":\"%s\"}", newStatus.name());
                auditLogDAO.insert(new AuditLog(0, currentUserId, "STATUS_CHANGE", "allocation", allocationId, oldVal, newVal, null), connection);

                connection.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    /**
     * Returns the remaining amount available
     * for a particular donation.
     */
    public BigDecimal getRemainingBalance(int donationId)
            throws SQLException {

        String sql =
            "SELECT d.amount - COALESCE(SUM(" +
            "CASE WHEN a.status <> 'CANCELLED' " +
            "THEN a.amount ELSE 0 END), 0) AS remaining " +
            "FROM donation d " +
            "LEFT JOIN allocation a " +
            "ON d.donation_id = a.donation_id " +
            "WHERE d.donation_id = ? " +
            "GROUP BY d.donation_id, d.amount";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, donationId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal("remaining");
                }

                throw new IllegalArgumentException(
                    "Donation does not exist."
                );
            }
        }
    }
}
