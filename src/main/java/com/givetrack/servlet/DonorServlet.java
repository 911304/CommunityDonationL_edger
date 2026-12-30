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

import com.givetrack.dto.ApiResponse;
import com.givetrack.model.AppUser;
import com.givetrack.model.Donor;
import com.givetrack.service.DonorService;
import com.givetrack.util.JsonUtil;

@WebServlet("/api/donors")
public class DonorServlet extends HttpServlet {

    private final DonorService donorService = new DonorService();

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
        String query = request.getParameter("q");

        try {
            if (idParam != null && !idParam.trim().isEmpty()) {
                int donorId = Integer.parseInt(idParam.trim());
                Donor donor = donorService.getDonor(donorId);
                if (donor != null) {
                    JsonUtil.sendResponse(response, HttpServletResponse.SC_OK, ApiResponse.ok(donor));
                } else {
                    JsonUtil.sendResponse(response, HttpServletResponse.SC_NOT_FOUND,
                            ApiResponse.error("Donor not found.", "NOT_FOUND"));
                }
                return;
            }

            List<Donor> list = donorService.search(query);
            JsonUtil.sendResponse(response, HttpServletResponse.SC_OK, ApiResponse.ok(list));

        } catch (NumberFormatException e) {
            JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiResponse.error("Invalid donor ID.", "INVALID_ID"));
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
            Donor donor = JsonUtil.fromJson(reader, Donor.class);
            if (donor == null || donor.getDonorName() == null || donor.getDonorName().trim().isEmpty()) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                        ApiResponse.error("Donor name is required.", "VALIDATION_ERROR"));
                return;
            }

            int currentUserId = getCurrentUserId(request);
            int generatedId = donorService.addDonor(donor, currentUserId);
            donor.setDonorId(generatedId);

            JsonUtil.sendResponse(response, HttpServletResponse.SC_CREATED,
                    ApiResponse.ok("Donor added successfully.", donor));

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
            Donor donor = JsonUtil.fromJson(reader, Donor.class);
            if (donor == null || donor.getDonorId() <= 0) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                        ApiResponse.error("Valid donor ID is required for update.", "VALIDATION_ERROR"));
                return;
            }

            int currentUserId = getCurrentUserId(request);
            boolean updated = donorService.updateDonor(donor, currentUserId);
            if (updated) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_OK,
                        ApiResponse.ok("Donor updated successfully.", donor));
            } else {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_NOT_FOUND,
                        ApiResponse.error("Donor not found.", "NOT_FOUND"));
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

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiResponse.error("Donor ID parameter is required.", "MISSING_PARAM"));
            return;
        }

        try {
            int donorId = Integer.parseInt(idParam.trim());
            int currentUserId = getCurrentUserId(request);
            boolean deleted = donorService.deleteDonor(donorId, currentUserId);
            if (deleted) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_OK,
                        ApiResponse.ok("Donor deleted successfully.", null));
            } else {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_NOT_FOUND,
                        ApiResponse.error("Donor not found.", "NOT_FOUND"));
            }

        } catch (IllegalStateException e) {
            JsonUtil.sendResponse(response, HttpServletResponse.SC_CONFLICT,
                    ApiResponse.error(e.getMessage(), "INTEGRITY_VIOLATION"));
        } catch (NumberFormatException e) {
            JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiResponse.error("Invalid donor ID.", "INVALID_ID"));
        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ApiResponse.error("Database error: " + e.getMessage(), "DB_ERROR"));
        }
    }
}
