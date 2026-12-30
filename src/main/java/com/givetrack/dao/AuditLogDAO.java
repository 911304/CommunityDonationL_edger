package com.givetrack.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.givetrack.model.AuditLog;
import com.givetrack.util.DBConnection;

public class AuditLogDAO {

    public int insert(AuditLog log, Connection conn) throws SQLException {
        String sql = "INSERT INTO audit_log (user_id, action_type, table_name, record_id, old_value, new_value) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, log.getUserId());
            ps.setString(2, log.getActionType());
            ps.setString(3, log.getTableName());
            ps.setInt(4, log.getRecordId());
            ps.setString(5, log.getOldValue());
            ps.setString(6, log.getNewValue());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public int insert(AuditLog log) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return insert(log, conn);
        }
    }

    public void log(int userId, String actionType, String tableName, int recordId, String oldValue, String newValue, Connection conn) {
        try {
            AuditLog log = new AuditLog(0, userId, actionType, tableName, recordId, oldValue, newValue, null);
            insert(log, conn);
        } catch (Exception e) {
            System.err.println("Audit log recording failed: " + e.getMessage());
        }
    }

    public void log(int userId, String actionType, String tableName, int recordId, String oldValue, String newValue) {
        try (Connection conn = DBConnection.getConnection()) {
            log(userId, actionType, tableName, recordId, oldValue, newValue, conn);
        } catch (Exception e) {
            System.err.println("Audit log connection failed: " + e.getMessage());
        }
    }

    public List<AuditLog> listRecent(int limit) throws SQLException {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT al.audit_id, al.user_id, al.action_type, al.table_name, al.record_id, " +
                     "al.old_value, al.new_value, al.changed_at, u.username, u.role AS user_role " +
                     "FROM audit_log al " +
                     "JOIN app_user u ON al.user_id = u.user_id " +
                     "ORDER BY al.changed_at DESC, al.audit_id DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapAuditLog(rs));
                }
            }
        }
        return list;
    }

    public List<AuditLog> listByTable(String tableName, int limit) throws SQLException {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT al.audit_id, al.user_id, al.action_type, al.table_name, al.record_id, " +
                     "al.old_value, al.new_value, al.changed_at, u.username, u.role AS user_role " +
                     "FROM audit_log al " +
                     "JOIN app_user u ON al.user_id = u.user_id " +
                     "WHERE al.table_name = ? " +
                     "ORDER BY al.changed_at DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tableName);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapAuditLog(rs));
                }
            }
        }
        return list;
    }

    private AuditLog mapAuditLog(ResultSet rs) throws SQLException {
        AuditLog log = new AuditLog(
            rs.getInt("audit_id"),
            rs.getInt("user_id"),
            rs.getString("action_type"),
            rs.getString("table_name"),
            rs.getInt("record_id"),
            rs.getString("old_value"),
            rs.getString("new_value"),
            rs.getTimestamp("changed_at")
        );
        log.setUsername(rs.getString("username"));
        log.setUserRole(rs.getString("user_role"));
        return log;
    }
}
