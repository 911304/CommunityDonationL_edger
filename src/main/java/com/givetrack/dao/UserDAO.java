package com.givetrack.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.givetrack.model.AppUser;
import com.givetrack.model.Role;
import com.givetrack.util.DBConnection;
import com.givetrack.util.PasswordUtil;

public class UserDAO {

    public AppUser findByEmail(String email) throws SQLException {
        String sql = "SELECT user_id, username, email, password_hash, role, is_active, created_at FROM app_user WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public AppUser findById(int userId) throws SQLException {
        String sql = "SELECT user_id, username, email, password_hash, role, is_active, created_at FROM app_user WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public AppUser authenticate(String email, String password) throws SQLException {
        AppUser user = findByEmail(email);
        if (user != null && user.isActive()) {
            if (PasswordUtil.checkPassword(password, user.getPasswordHash())) {
                return user;
            }
        }
        return null;
    }

    public List<AppUser> listAll() throws SQLException {
        List<AppUser> list = new ArrayList<>();
        String sql = "SELECT user_id, username, email, password_hash, role, is_active, created_at FROM app_user ORDER BY user_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
        }
        return list;
    }

    public boolean updateStatus(int userId, boolean isActive) throws SQLException {
        String sql = "UPDATE app_user SET is_active = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, isActive);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private AppUser mapUser(ResultSet rs) throws SQLException {
        return new AppUser(
            rs.getInt("user_id"),
            rs.getString("username"),
            rs.getString("email"),
            rs.getString("password_hash"),
            Role.fromString(rs.getString("role")),
            rs.getBoolean("is_active"),
            rs.getTimestamp("created_at")
        );
    }
}
