package com.givetrack.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.givetrack.model.Donor;
import com.givetrack.util.DBConnection;

public class DonorDAO {

    public int insert(Donor donor) throws SQLException {
        String sql = "INSERT INTO donor (donor_name, phone, email, address) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, donor.getDonorName());
            ps.setString(2, donor.getPhone());
            ps.setString(3, donor.getEmail());
            ps.setString(4, donor.getAddress());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public boolean update(Donor donor) throws SQLException {
        String sql = "UPDATE donor SET donor_name = ?, phone = ?, email = ?, address = ? WHERE donor_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, donor.getDonorName());
            ps.setString(2, donor.getPhone());
            ps.setString(3, donor.getEmail());
            ps.setString(4, donor.getAddress());
            ps.setInt(5, donor.getDonorId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int donorId) throws SQLException {
        String sql = "DELETE FROM donor WHERE donor_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasDonations(int donorId) throws SQLException {
        String sql = "SELECT 1 FROM donation WHERE donor_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Donor findById(int donorId) throws SQLException {
        String sql = "SELECT d.donor_id, d.donor_name, d.phone, d.email, d.address, d.created_at, " +
                     "COALESCE(SUM(dn.amount), 0) AS total_donated, COUNT(dn.donation_id) AS donation_count " +
                     "FROM donor d " +
                     "LEFT JOIN donation dn ON d.donor_id = dn.donor_id " +
                     "WHERE d.donor_id = ? " +
                     "GROUP BY d.donor_id, d.donor_name, d.phone, d.email, d.address, d.created_at";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapDonor(rs);
                }
            }
        }
        return null;
    }

    public List<Donor> listAll() throws SQLException {
        List<Donor> list = new ArrayList<>();
        String sql = "SELECT d.donor_id, d.donor_name, d.phone, d.email, d.address, d.created_at, " +
                     "COALESCE(SUM(dn.amount), 0) AS total_donated, COUNT(dn.donation_id) AS donation_count " +
                     "FROM donor d " +
                     "LEFT JOIN donation dn ON d.donor_id = dn.donor_id " +
                     "GROUP BY d.donor_id, d.donor_name, d.phone, d.email, d.address, d.created_at " +
                     "ORDER BY d.donor_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapDonor(rs));
            }
        }
        return list;
    }

    public List<Donor> search(String query) throws SQLException {
        if (query == null || query.trim().isEmpty()) {
            return listAll();
        }
        List<Donor> list = new ArrayList<>();
        String pattern = "%" + query.trim() + "%";
        String sql = "SELECT d.donor_id, d.donor_name, d.phone, d.email, d.address, d.created_at, " +
                     "COALESCE(SUM(dn.amount), 0) AS total_donated, COUNT(dn.donation_id) AS donation_count " +
                     "FROM donor d " +
                     "LEFT JOIN donation dn ON d.donor_id = dn.donor_id " +
                     "WHERE d.donor_name LIKE ? OR d.phone LIKE ? OR d.email LIKE ? OR d.address LIKE ? " +
                     "GROUP BY d.donor_id, d.donor_name, d.phone, d.email, d.address, d.created_at " +
                     "ORDER BY d.donor_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapDonor(rs));
                }
            }
        }
        return list;
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM donor";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    private Donor mapDonor(ResultSet rs) throws SQLException {
        Donor donor = new Donor(
            rs.getInt("donor_id"),
            rs.getString("donor_name"),
            rs.getString("phone"),
            rs.getString("email"),
            rs.getString("address"),
            rs.getTimestamp("created_at")
        );
        donor.setTotalDonated(rs.getBigDecimal("total_donated"));
        donor.setDonationCount(rs.getInt("donation_count"));
        return donor;
    }
}
