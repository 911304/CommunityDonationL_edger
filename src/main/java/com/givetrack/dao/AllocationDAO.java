package com.givetrack.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.givetrack.model.Allocation;
import com.givetrack.model.AllocationStatus;
import com.givetrack.util.DBConnection;

public class AllocationDAO {

    public int insert(Allocation allocation, Connection conn) throws SQLException {
        String sql = "INSERT INTO allocation (donation_id, beneficiary_id, admin_id, amount, allocation_date, purpose, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, allocation.getDonationId());
            ps.setInt(2, allocation.getBeneficiaryId());
            ps.setInt(3, allocation.getAdminId());
            ps.setBigDecimal(4, allocation.getAmount());
            ps.setDate(5, allocation.getAllocationDate());
            ps.setString(6, allocation.getPurpose());
            ps.setString(7, allocation.getStatus() != null ? allocation.getStatus().name() : AllocationStatus.PENDING.name());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public boolean updateStatus(int allocationId, AllocationStatus newStatus, Connection conn) throws SQLException {
        String sql = "UPDATE allocation SET status = ? WHERE allocation_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus.name());
            ps.setInt(2, allocationId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int allocationId, AllocationStatus newStatus) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return updateStatus(allocationId, newStatus, conn);
        }
    }

    public Allocation findById(int allocationId) throws SQLException {
        String sql = "SELECT a.allocation_id, a.donation_id, a.beneficiary_id, a.admin_id, a.amount, " +
                     "a.allocation_date, a.purpose, a.status, a.created_at, " +
                     "b.beneficiary_name, dn.donor_name, adm.admin_name, d.amount AS donation_amount " +
                     "FROM allocation a " +
                     "JOIN beneficiary b ON a.beneficiary_id = b.beneficiary_id " +
                     "JOIN donation d ON a.donation_id = d.donation_id " +
                     "JOIN donor dn ON d.donor_id = dn.donor_id " +
                     "JOIN admin adm ON a.admin_id = adm.admin_id " +
                     "WHERE a.allocation_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, allocationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAllocation(rs);
                }
            }
        }
        return null;
    }

    public List<Allocation> listAllWithDetails() throws SQLException {
        List<Allocation> list = new ArrayList<>();
        String sql = "SELECT a.allocation_id, a.donation_id, a.beneficiary_id, a.admin_id, a.amount, " +
                     "a.allocation_date, a.purpose, a.status, a.created_at, " +
                     "b.beneficiary_name, dn.donor_name, adm.admin_name, d.amount AS donation_amount " +
                     "FROM allocation a " +
                     "JOIN beneficiary b ON a.beneficiary_id = b.beneficiary_id " +
                     "JOIN donation d ON a.donation_id = d.donation_id " +
                     "JOIN donor dn ON d.donor_id = dn.donor_id " +
                     "JOIN admin adm ON a.admin_id = adm.admin_id " +
                     "ORDER BY a.allocation_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapAllocation(rs));
            }
        }
        return list;
    }

    public List<Allocation> listRecent(int limit) throws SQLException {
        List<Allocation> list = new ArrayList<>();
        String sql = "SELECT a.allocation_id, a.donation_id, a.beneficiary_id, a.admin_id, a.amount, " +
                     "a.allocation_date, a.purpose, a.status, a.created_at, " +
                     "b.beneficiary_name, dn.donor_name, adm.admin_name, d.amount AS donation_amount " +
                     "FROM allocation a " +
                     "JOIN beneficiary b ON a.beneficiary_id = b.beneficiary_id " +
                     "JOIN donation d ON a.donation_id = d.donation_id " +
                     "JOIN donor dn ON d.donor_id = dn.donor_id " +
                     "JOIN admin adm ON a.admin_id = adm.admin_id " +
                     "ORDER BY a.allocation_date DESC, a.allocation_id DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapAllocation(rs));
                }
            }
        }
        return list;
    }

    public List<Allocation> listByDonationId(int donationId) throws SQLException {
        List<Allocation> list = new ArrayList<>();
        String sql = "SELECT a.allocation_id, a.donation_id, a.beneficiary_id, a.admin_id, a.amount, " +
                     "a.allocation_date, a.purpose, a.status, a.created_at, " +
                     "b.beneficiary_name, dn.donor_name, adm.admin_name, d.amount AS donation_amount " +
                     "FROM allocation a " +
                     "JOIN beneficiary b ON a.beneficiary_id = b.beneficiary_id " +
                     "JOIN donation d ON a.donation_id = d.donation_id " +
                     "JOIN donor dn ON d.donor_id = dn.donor_id " +
                     "JOIN admin adm ON a.admin_id = adm.admin_id " +
                     "WHERE a.donation_id = ? " +
                     "ORDER BY a.allocation_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donationId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapAllocation(rs));
                }
            }
        }
        return list;
    }

    public BigDecimal getTotalAllocated() throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM allocation WHERE status <> 'CANCELLED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    public int countByStatus(AllocationStatus status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM allocation WHERE status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<Allocation> search(String query) throws SQLException {
        if (query == null || query.trim().isEmpty()) {
            return listAllWithDetails();
        }
        List<Allocation> list = new ArrayList<>();
        String pattern = "%" + query.trim() + "%";
        String sql = "SELECT a.allocation_id, a.donation_id, a.beneficiary_id, a.admin_id, a.amount, " +
                     "a.allocation_date, a.purpose, a.status, a.created_at, " +
                     "b.beneficiary_name, dn.donor_name, adm.admin_name, d.amount AS donation_amount " +
                     "FROM allocation a " +
                     "JOIN beneficiary b ON a.beneficiary_id = b.beneficiary_id " +
                     "JOIN donation d ON a.donation_id = d.donation_id " +
                     "JOIN donor dn ON d.donor_id = dn.donor_id " +
                     "JOIN admin adm ON a.admin_id = adm.admin_id " +
                     "WHERE b.beneficiary_name LIKE ? OR dn.donor_name LIKE ? OR a.purpose LIKE ? OR a.status LIKE ? " +
                     "ORDER BY a.allocation_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapAllocation(rs));
                }
            }
        }
        return list;
    }

    private Allocation mapAllocation(ResultSet rs) throws SQLException {
        Allocation a = new Allocation(
            rs.getInt("allocation_id"),
            rs.getInt("donation_id"),
            rs.getInt("beneficiary_id"),
            rs.getInt("admin_id"),
            rs.getBigDecimal("amount"),
            rs.getDate("allocation_date"),
            rs.getString("purpose"),
            AllocationStatus.fromString(rs.getString("status")),
            rs.getTimestamp("created_at")
        );
        a.setBeneficiaryName(rs.getString("beneficiary_name"));
        a.setDonorName(rs.getString("donor_name"));
        a.setAdminName(rs.getString("admin_name"));
        a.setDonationAmount(rs.getBigDecimal("donation_amount"));
        return a;
    }
}
