package com.givetrack.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.givetrack.dao.AuditLogDAO;
import com.givetrack.dto.ApiResponse;
import com.givetrack.model.AuditLog;
import com.givetrack.util.JsonUtil;

@WebServlet("/api/audit-logs")
public class AuditLogServlet extends HttpServlet {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String table = request.getParameter("table");
        String limitParam = request.getParameter("limit");

        int limit = 50;
        if (limitParam != null && !limitParam.trim().isEmpty()) {
            try {
                limit = Math.min(200, Math.max(1, Integer.parseInt(limitParam.trim())));
            } catch (NumberFormatException ignored) {}
        }

        try {
            List<AuditLog> list;
            if (table != null && !table.trim().isEmpty()) {
                list = auditLogDAO.listByTable(table.trim(), limit);
            } else {
                list = auditLogDAO.listRecent(limit);
            }
            JsonUtil.sendResponse(response, HttpServletResponse.SC_OK, ApiResponse.ok(list));

        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ApiResponse.error("Database error: " + e.getMessage(), "DB_ERROR"));
        }
    }
}
