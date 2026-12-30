package com.givetrack.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.givetrack.model.Donation;
import com.givetrack.util.DBConnection;

public class DonationDAO {

    public int insert(Donation donation) throws SQLException {
        String sql = "INSERT INTO donation (donor_id, admin_id, amount, donation_date, payment_mode, purpose) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, donation.getDonorId());
            ps.setInt(2, donation.getAdminId());
            ps.setBigDecimal(3, donation.getAmount());
            ps.setDate(4, donation.getDonationDate());
            ps.setString(5, donation.getPaymentMode());
            ps.setString(6, donation.getPurpose());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public Donation findById(int donationId) throws SQLException {
        String sql = "SELECT d.donation_id, d.donor_id, d.admin_id, d.amount, d.donation_date, d.payment_mode, d.purpose, d.created_at, " +
                     "dn.donor_name, adm.admin_name, " +
                     "COALESCE(SUM(CASE WHEN a.status <> 'CANCELLED' THEN a.amount ELSE 0 END), 0) AS allocated_amount, " +
                     "(d.amount - COALESCE(SUM(CASE WHEN a.status <> 'CANCELLED' THEN a.amount ELSE 0 END), 0)) AS remaining_balance " +
                     "FROM donation d " +
                     "JOIN donor dn ON d.donor_id = dn.donor_id " +
                     "JOIN admin adm ON d.admin_id = adm.admin_id " +
                     "LEFT JOIN allocation a ON d.donation_id = a.donation_id " +
                     "WHERE d.donation_id = ? " +
                     "GROUP BY d.donation_id, d.donor_id, d.admin_id, d.amount, d.donation_date, d.payment_mode, d.purpose, d.created_at, dn.donor_name, adm.admin_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapDonation(rs);
                }
            }
        }
        return null;
    }

    public List<Donation> listAllWithBalances() throws SQLException {
        List<Donation> list = new ArrayList<>();
        String sql = "SELECT d.donation_id, d.donor_id, d.admin_id, d.amount, d.donation_date, d.payment_mode, d.purpose, d.created_at, " +
                     "dn.donor_name, adm.admin_name, " +
                     "COALESCE(SUM(CASE WHEN a.status <> 'CANCELLED' THEN a.amount ELSE 0 END), 0) AS allocated_amount, " +
                     "(d.amount - COALESCE(SUM(CASE WHEN a.status <> 'CANCELLED' THEN a.amount ELSE 0 END), 0)) AS remaining_balance " +
                     "FROM donation d " +
                     "JOIN donor dn ON d.donor_id = dn.donor_id " +
                     "JOIN admin adm ON d.admin_id = adm.admin_id " +
                     "LEFT JOIN allocation a ON d.donation_id = a.donation_id " +
                     "GROUP BY d.donation_id, d.donor_id, d.admin_id, d.amount, d.donation_date, d.payment_mode, d.purpose, d.created_at, dn.donor_name, adm.admin_name " +
                     "ORDER BY d.donation_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapDonation(rs));
            }
        }
        return list;
    }

    public List<Donation> listAvailableForAllocation() throws SQLException {
        List<Donation> list = new ArrayList<>();
        String sql = "SELECT d.donation_id, d.donor_id, d.admin_id, d.amount, d.donation_date, d.payment_mode, d.purpose, d.created_at, " +
                     "dn.donor_name, adm.admin_name, " +
                     "COALESCE(SUM(CASE WHEN a.status <> 'CANCELLED' THEN a.amount ELSE 0 END), 0) AS allocated_amount, " +
                     "(d.amount - COALESCE(SUM(CASE WHEN a.status <> 'CANCELLED' THEN a.amount ELSE 0 END), 0)) AS remaining_balance " +
                     "FROM donation d " +
                     "JOIN donor dn ON d.donor_id = dn.donor_id " +
                     "JOIN admin adm ON d.admin_id = adm.admin_id " +
                     "LEFT JOIN allocation a ON d.donation_id = a.donation_id " +
                     "GROUP BY d.donation_id, d.donor_id, d.admin_id, d.amount, d.donation_date, d.payment_mode, d.purpose, d.created_at, dn.donor_name, adm.admin_name " +
                     "HAVING remaining_balance > 0 " +
                     "ORDER BY d.donation_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapDonation(rs));
            }
        }
        return list;
    }

    public List<Donation> listRecent(int limit) throws SQLException {
        List<Donation> list = new ArrayList<>();
        String sql = "SELECT d.donation_id, d.donor_id, d.admin_id, d.amount, d.donation_date, d.payment_mode, d.purpose, d.created_at, " +
                     "dn.donor_name, adm.admin_name, " +
                     "COALESCE(SUM(CASE WHEN a.status <> 'CANCELLED' THEN a.amount ELSE 0 END), 0) AS allocated_amount, " +
                     "(d.amount - COALESCE(SUM(CASE WHEN a.status <> 'CANCELLED' THEN a.amount ELSE 0 END), 0)) AS remaining_balance " +
                     "FROM donation d " +
                     "JOIN donor dn ON d.donor_id = dn.donor_id " +
                     "JOIN admin adm ON d.admin_id = adm.admin_id " +
                     "LEFT JOIN allocation a ON d.donation_id = a.donation_id " +
                     "GROUP BY d.donation_id, d.donor_id, d.admin_id, d.amount, d.donation_date, d.payment_mode, d.purpose, d.created_at, dn.donor_name, adm.admin_name " +
                     "ORDER BY d.donation_date DESC, d.donation_id DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapDonation(rs));
                }
            }
        }
        return list;
    }

    public BigDecimal getTotalDonations() throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM donation";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }
        return BigDecimal.ZERO;
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM donation";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public List<Donation> search(String query) throws SQLException {
        if (query == null || query.trim().isEmpty()) {
            return listAllWithBalances();
        }
        List<Donation> list = new ArrayList<>();
        String pattern = "%" + query.trim() + "%";
        String sql = "SELECT d.donation_id, d.donor_id, d.admin_id, d.amount, d.donation_date, d.payment_mode, d.purpose, d.created_at, " +
                     "dn.donor_name, adm.admin_name, " +
                     "COALESCE(SUM(CASE WHEN a.status <> 'CANCELLED' THEN a.amount ELSE 0 END), 0) AS allocated_amount, " +
                     "(d.amount - COALESCE(SUM(CASE WHEN a.status <> 'CANCELLED' THEN a.amount ELSE 0 END), 0)) AS remaining_balance " +
                     "FROM donation d " +
                     "JOIN donor dn ON d.donor_id = dn.donor_id " +
                     "JOIN admin adm ON d.admin_id = adm.admin_id " +
                     "LEFT JOIN allocation a ON d.donation_id = a.donation_id " +
                     "WHERE dn.donor_name LIKE ? OR d.payment_mode LIKE ? OR d.purpose LIKE ? " +
                     "GROUP BY d.donation_id, d.donor_id, d.admin_id, d.amount, d.donation_date, d.payment_mode, d.purpose, d.created_at, dn.donor_name, adm.admin_name " +
                     "ORDER BY d.donation_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapDonation(rs));
                }
            }
        }
        return list;
    }

    private Donation mapDonation(ResultSet rs) throws SQLException {
        Donation d = new Donation(
            rs.getInt("donation_id"),
            rs.getInt("donor_id"),
            rs.getInt("admin_id"),
            rs.getBigDecimal("amount"),
            rs.getDate("donation_date"),
            rs.getString("payment_mode"),
            rs.getString("purpose"),
            rs.getTimestamp("created_at")
        );
        d.setDonorName(rs.getString("donor_name"));
        d.setAdminName(rs.getString("admin_name"));
        d.setAllocatedAmount(rs.getBigDecimal("allocated_amount"));
        d.setRemainingBalance(rs.getBigDecimal("remaining_balance"));
        return d;
    }
}
