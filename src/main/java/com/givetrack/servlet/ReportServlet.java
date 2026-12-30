package com.givetrack.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.givetrack.dto.ApiResponse;
import com.givetrack.util.DBConnection;
import com.givetrack.util.JsonUtil;

@WebServlet("/api/reports/summary")
public class ReportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        try (Connection conn = DBConnection.getConnection()) {
            Map<String, Object> summary = new HashMap<>();

            // 1. Payment mode distribution
            List<Map<String, Object>> paymentModes = new ArrayList<>();
            String modeSql = "SELECT COALESCE(payment_mode, 'Unknown') AS mode, " +
                             "COUNT(*) AS count, COALESCE(SUM(amount), 0) AS total " +
                             "FROM donation GROUP BY payment_mode";
            try (PreparedStatement ps = conn.prepareStatement(modeSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("mode", rs.getString("mode"));
                    item.put("count", rs.getInt("count"));
                    item.put("total", rs.getBigDecimal("total"));
                    paymentModes.add(item);
                }
            }
            summary.put("paymentModes", paymentModes);

            // 2. Allocation status breakdown
            List<Map<String, Object>> statusBreakdown = new ArrayList<>();
            String statusSql = "SELECT status, COUNT(*) AS count, COALESCE(SUM(amount), 0) AS total " +
                               "FROM allocation GROUP BY status";
            try (PreparedStatement ps = conn.prepareStatement(statusSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("status", rs.getString("status"));
                    item.put("count", rs.getInt("count"));
                    item.put("total", rs.getBigDecimal("total"));
                    statusBreakdown.add(item);
                }
            }
            summary.put("statusBreakdown", statusBreakdown);

            // 3. Top Donors
            List<Map<String, Object>> topDonors = new ArrayList<>();
            String donorSql = "SELECT d.donor_name, COUNT(dn.donation_id) AS donation_count, " +
                              "COALESCE(SUM(dn.amount), 0) AS total_amount " +
                              "FROM donor d " +
                              "JOIN donation dn ON d.donor_id = dn.donor_id " +
                              "GROUP BY d.donor_id, d.donor_name " +
                              "ORDER BY total_amount DESC LIMIT 5";
            try (PreparedStatement ps = conn.prepareStatement(donorSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("donorName", rs.getString("donor_name"));
                    item.put("count", rs.getInt("donation_count"));
                    item.put("total", rs.getBigDecimal("total_amount"));
                    topDonors.add(item);
                }
            }
            summary.put("topDonors", topDonors);

            // 4. Overall Totals
            BigDecimal totalDonations = BigDecimal.ZERO;
            BigDecimal totalAllocated = BigDecimal.ZERO;

            try (PreparedStatement ps = conn.prepareStatement("SELECT COALESCE(SUM(amount), 0) FROM donation");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalDonations = rs.getBigDecimal(1);
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COALESCE(SUM(amount), 0) FROM allocation WHERE status <> 'CANCELLED'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalAllocated = rs.getBigDecimal(1);
            }

            summary.put("totalDonations", totalDonations);
            summary.put("totalAllocated", totalAllocated);
            summary.put("remainingBalance", totalDonations.subtract(totalAllocated));

            JsonUtil.sendResponse(response, HttpServletResponse.SC_OK,
                    ApiResponse.ok("Ledger summary generated successfully.", summary));

        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ApiResponse.error("Failed to generate summary report: " + e.getMessage(), "DB_ERROR"));
        }
    }
}
