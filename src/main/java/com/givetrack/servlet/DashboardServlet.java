package com.givetrack.servlet;

import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.givetrack.dao.DashboardDAO;
import com.givetrack.dto.ApiResponse;
import com.givetrack.dto.DashboardStatsDTO;
import com.givetrack.util.JsonUtil;

@WebServlet("/api/dashboard/stats")
public class DashboardServlet extends HttpServlet {

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            DashboardStatsDTO stats = dashboardDAO.getStats();
            JsonUtil.sendResponse(response, HttpServletResponse.SC_OK,
                    ApiResponse.ok("Live dashboard statistics loaded successfully.", stats));
        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ApiResponse.error("Failed to load dashboard statistics: " + e.getMessage(), "DB_ERROR"));
        }
    }
}
