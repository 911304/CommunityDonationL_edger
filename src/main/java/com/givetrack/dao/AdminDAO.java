package com.givetrack.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.givetrack.model.Admin;
import com.givetrack.util.DBConnection;

public class AdminDAO {

    public Admin findById(int adminId) throws SQLException {
        String sql = "SELECT admin_id, admin_name, email, password_hash, created_at FROM admin WHERE admin_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAdmin(rs);
                }
            }
        }
        return null;
    }

    public Admin findByEmail(String email) throws SQLException {
        String sql = "SELECT admin_id, admin_name, email, password_hash, created_at FROM admin WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAdmin(rs);
                }
            }
        }
        return null;
    }

    public int getFirstAdminId() throws SQLException {
        String sql = "SELECT admin_id FROM admin ORDER BY admin_id ASC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("admin_id");
            }
        }
        return 1; // Default fallback to 1
    }

    private Admin mapAdmin(ResultSet rs) throws SQLException {
        return new Admin(
            rs.getInt("admin_id"),
            rs.getString("admin_name"),
            rs.getString("email"),
            rs.getString("password_hash"),
            rs.getTimestamp("created_at")
        );
    }
}
