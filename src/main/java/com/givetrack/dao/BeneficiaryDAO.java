package com.givetrack.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.givetrack.model.Beneficiary;
import com.givetrack.util.DBConnection;

public class BeneficiaryDAO {

    public int insert(Beneficiary beneficiary) throws SQLException {
        String sql = "INSERT INTO beneficiary (beneficiary_name, phone, address, requirement_details) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, beneficiary.getBeneficiaryName());
            ps.setString(2, beneficiary.getPhone());
            ps.setString(3, beneficiary.getAddress());
            ps.setString(4, beneficiary.getRequirementDetails());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public boolean update(Beneficiary beneficiary) throws SQLException {
        String sql = "UPDATE beneficiary SET beneficiary_name = ?, phone = ?, address = ?, requirement_details = ? WHERE beneficiary_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, beneficiary.getBeneficiaryName());
            ps.setString(2, beneficiary.getPhone());
            ps.setString(3, beneficiary.getAddress());
            ps.setString(4, beneficiary.getRequirementDetails());
            ps.setInt(5, beneficiary.getBeneficiaryId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int beneficiaryId) throws SQLException {
        String sql = "DELETE FROM beneficiary WHERE beneficiary_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, beneficiaryId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasAllocations(int beneficiaryId) throws SQLException {
        String sql = "SELECT 1 FROM allocation WHERE beneficiary_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, beneficiaryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Beneficiary findById(int beneficiaryId) throws SQLException {
        String sql = "SELECT b.beneficiary_id, b.beneficiary_name, b.phone, b.address, b.requirement_details, b.created_at, " +
                     "COALESCE(SUM(CASE WHEN a.status <> 'CANCELLED' THEN a.amount ELSE 0 END), 0) AS total_allocated, " +
                     "COUNT(CASE WHEN a.status <> 'CANCELLED' THEN a.allocation_id END) AS allocation_count " +
                     "FROM beneficiary b " +
                     "LEFT JOIN allocation a ON b.beneficiary_id = a.beneficiary_id " +
                     "WHERE b.beneficiary_id = ? " +
                     "GROUP BY b.beneficiary_id, b.beneficiary_name, b.phone, b.address, b.requirement_details, b.created_at";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, beneficiaryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapBeneficiary(rs);
                }
            }
        }
        return null;
    }

    public List<Beneficiary> listAll() throws SQLException {
        List<Beneficiary> list = new ArrayList<>();
        String sql = "SELECT b.beneficiary_id, b.beneficiary_name, b.phone, b.address, b.requirement_details, b.created_at, " +
                     "COALESCE(SUM(CASE WHEN a.status <> 'CANCELLED' THEN a.amount ELSE 0 END), 0) AS total_allocated, " +
                     "COUNT(CASE WHEN a.status <> 'CANCELLED' THEN a.allocation_id END) AS allocation_count " +
                     "FROM beneficiary b " +
                     "LEFT JOIN allocation a ON b.beneficiary_id = a.beneficiary_id " +
                     "GROUP BY b.beneficiary_id, b.beneficiary_name, b.phone, b.address, b.requirement_details, b.created_at " +
                     "ORDER BY b.beneficiary_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapBeneficiary(rs));
            }
        }
        return list;
    }

    public List<Beneficiary> search(String query) throws SQLException {
        if (query == null || query.trim().isEmpty()) {
            return listAll();
        }
        List<Beneficiary> list = new ArrayList<>();
        String pattern = "%" + query.trim() + "%";
        String sql = "SELECT b.beneficiary_id, b.beneficiary_name, b.phone, b.address, b.requirement_details, b.created_at, " +
                     "COALESCE(SUM(CASE WHEN a.status <> 'CANCELLED' THEN a.amount ELSE 0 END), 0) AS total_allocated, " +
                     "COUNT(CASE WHEN a.status <> 'CANCELLED' THEN a.allocation_id END) AS allocation_count " +
                     "FROM beneficiary b " +
                     "LEFT JOIN allocation a ON b.beneficiary_id = a.beneficiary_id " +
                     "WHERE b.beneficiary_name LIKE ? OR b.phone LIKE ? OR b.address LIKE ? OR b.requirement_details LIKE ? " +
                     "GROUP BY b.beneficiary_id, b.beneficiary_name, b.phone, b.address, b.requirement_details, b.created_at " +
                     "ORDER BY b.beneficiary_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBeneficiary(rs));
                }
            }
        }
        return list;
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM beneficiary";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    private Beneficiary mapBeneficiary(ResultSet rs) throws SQLException {
        Beneficiary b = new Beneficiary(
            rs.getInt("beneficiary_id"),
            rs.getString("beneficiary_name"),
            rs.getString("phone"),
            rs.getString("address"),
            rs.getString("requirement_details"),
            rs.getTimestamp("created_at")
        );
        b.setTotalAllocated(rs.getBigDecimal("total_allocated"));
        b.setAllocationCount(rs.getInt("allocation_count"));
        return b;
    }
}
