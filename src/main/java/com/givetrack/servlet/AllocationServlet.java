package com.givetrack.servlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.givetrack.dao.AdminDAO;
import com.givetrack.dao.AllocationDAO;
import com.givetrack.dto.ApiResponse;
import com.givetrack.model.Allocation;
import com.givetrack.model.AllocationStatus;
import com.givetrack.model.AppUser;
import com.givetrack.service.AllocationService;
import com.givetrack.util.JsonUtil;

@WebServlet(urlPatterns = {"/api/allocations", "/api/allocations/*"})
public class AllocationServlet extends HttpServlet {

    private final AllocationService allocationService = new AllocationService();
    private final AllocationDAO allocationDAO = new AllocationDAO();
    private final AdminDAO adminDAO = new AdminDAO();

    private int getCurrentUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            AppUser user = (AppUser) session.getAttribute("user");
            if (user != null) return user.getUserId();
        }
        return 1;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");
        String donationIdParam = request.getParameter("donationId");
        String query = request.getParameter("q");

        try {
            // 1. Get by ID
            if (idParam != null && !idParam.trim().isEmpty()) {
                int allocationId = Integer.parseInt(idParam.trim());
                Allocation allocation = allocationDAO.findById(allocationId);
                if (allocation != null) {
                    JsonUtil.sendResponse(response, HttpServletResponse.SC_OK, ApiResponse.ok(allocation));
                } else {
                    JsonUtil.sendResponse(response, HttpServletResponse.SC_NOT_FOUND,
                            ApiResponse.error("Allocation record not found.", "NOT_FOUND"));
                }
                return;
            }

            // 2. Filter by Donation ID
            if (donationIdParam != null && !donationIdParam.trim().isEmpty()) {
                int donationId = Integer.parseInt(donationIdParam.trim());
                List<Allocation> list = allocationDAO.listByDonationId(donationId);
                JsonUtil.sendResponse(response, HttpServletResponse.SC_OK, ApiResponse.ok(list));
                return;
            }

            // 3. Search or list all
            List<Allocation> list = allocationDAO.search(query);
            JsonUtil.sendResponse(response, HttpServletResponse.SC_OK, ApiResponse.ok(list));

        } catch (NumberFormatException e) {
            JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiResponse.error("Invalid numeric ID parameter.", "INVALID_ID"));
        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ApiResponse.error("Database error: " + e.getMessage(), "DB_ERROR"));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try (BufferedReader reader = request.getReader()) {
            Allocation allocation = JsonUtil.fromJson(reader, Allocation.class);
            if (allocation == null) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                        ApiResponse.error("Allocation payload is missing.", "VALIDATION_ERROR"));
                return;
            }

            int currentUserId = getCurrentUserId(request);
            int adminId = allocation.getAdminId();
            if (adminId <= 0) {
                adminId = adminDAO.getFirstAdminId();
            }

            AllocationStatus initialStatus = allocation.getStatus();
            if (initialStatus == null) {
                initialStatus = AllocationStatus.ALLOCATED;
            }

            int generatedId = allocationService.createAllocation(
                allocation.getDonationId(),
                allocation.getBeneficiaryId(),
                adminId,
                allocation.getAmount(),
                allocation.getPurpose(),
                currentUserId,
                initialStatus
            );

            Allocation created = allocationDAO.findById(generatedId);
            JsonUtil.sendResponse(response, HttpServletResponse.SC_CREATED,
                    ApiResponse.ok("Allocation successfully recorded.", created));

        } catch (IllegalArgumentException e) {
            JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiResponse.error(e.getMessage(), "VALIDATION_ERROR"));
        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ApiResponse.error("Database error: " + e.getMessage(), "DB_ERROR"));
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try (BufferedReader reader = request.getReader()) {
            Allocation req = JsonUtil.fromJson(reader, Allocation.class);
            if (req == null || req.getAllocationId() <= 0 || req.getStatus() == null) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                        ApiResponse.error("Allocation ID and target Status are required.", "VALIDATION_ERROR"));
                return;
            }

            int currentUserId = getCurrentUserId(request);
            boolean updated = allocationService.updateStatus(req.getAllocationId(), req.getStatus(), currentUserId);
            if (updated) {
                Allocation updatedAlloc = allocationDAO.findById(req.getAllocationId());
                JsonUtil.sendResponse(response, HttpServletResponse.SC_OK,
                        ApiResponse.ok("Allocation status updated to " + req.getStatus() + ".", updatedAlloc));
            } else {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_NOT_FOUND,
                        ApiResponse.error("Allocation record not found.", "NOT_FOUND"));
            }

        } catch (IllegalArgumentException e) {
            JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiResponse.error(e.getMessage(), "VALIDATION_ERROR"));
        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ApiResponse.error("Database error: " + e.getMessage(), "DB_ERROR"));
        }
    }
}
