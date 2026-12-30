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
import com.givetrack.model.Donation;
import com.givetrack.service.DonationService;
import com.givetrack.util.JsonUtil;

@WebServlet(urlPatterns = {"/api/donations", "/api/donations/*"})
public class DonationServlet extends HttpServlet {

    private final DonationService donationService = new DonationService();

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

        String path = request.getRequestURI();
        String idParam = request.getParameter("id");
        String availableParam = request.getParameter("available");
        String query = request.getParameter("q");

        try {
            // 1. Get by ID
            if (idParam != null && !idParam.trim().isEmpty()) {
                int donationId = Integer.parseInt(idParam.trim());
                Donation donation = donationService.getDonation(donationId);
                if (donation != null) {
                    JsonUtil.sendResponse(response, HttpServletResponse.SC_OK, ApiResponse.ok(donation));
                } else {
                    JsonUtil.sendResponse(response, HttpServletResponse.SC_NOT_FOUND,
                            ApiResponse.error("Donation record not found.", "NOT_FOUND"));
                }
                return;
            }

            // 2. Filter available donations (balance > 0)
            if ("true".equalsIgnoreCase(availableParam) || path.endsWith("/available")) {
                List<Donation> availableList = donationService.listAvailable();
                JsonUtil.sendResponse(response, HttpServletResponse.SC_OK, ApiResponse.ok(availableList));
                return;
            }

            // 3. Search or list all
            List<Donation> list = donationService.search(query);
            JsonUtil.sendResponse(response, HttpServletResponse.SC_OK, ApiResponse.ok(list));

        } catch (NumberFormatException e) {
            JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiResponse.error("Invalid donation ID.", "INVALID_ID"));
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
            Donation donation = JsonUtil.fromJson(reader, Donation.class);
            if (donation == null) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                        ApiResponse.error("Donation payload is missing.", "VALIDATION_ERROR"));
                return;
            }

            int currentUserId = getCurrentUserId(request);
            int generatedId = donationService.createDonation(donation, currentUserId);
            donation.setDonationId(generatedId);

            JsonUtil.sendResponse(response, HttpServletResponse.SC_CREATED,
                    ApiResponse.ok("Donation recorded successfully.", donation));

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
