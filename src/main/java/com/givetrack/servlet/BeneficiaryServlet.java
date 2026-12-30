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
import com.givetrack.model.Beneficiary;
import com.givetrack.service.BeneficiaryService;
import com.givetrack.util.JsonUtil;

@WebServlet("/api/beneficiaries")
public class BeneficiaryServlet extends HttpServlet {

    private final BeneficiaryService beneficiaryService = new BeneficiaryService();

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
                int beneficiaryId = Integer.parseInt(idParam.trim());
                Beneficiary beneficiary = beneficiaryService.getBeneficiary(beneficiaryId);
                if (beneficiary != null) {
                    JsonUtil.sendResponse(response, HttpServletResponse.SC_OK, ApiResponse.ok(beneficiary));
                } else {
                    JsonUtil.sendResponse(response, HttpServletResponse.SC_NOT_FOUND,
                            ApiResponse.error("Beneficiary not found.", "NOT_FOUND"));
                }
                return;
            }

            List<Beneficiary> list = beneficiaryService.search(query);
            JsonUtil.sendResponse(response, HttpServletResponse.SC_OK, ApiResponse.ok(list));

        } catch (NumberFormatException e) {
            JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiResponse.error("Invalid beneficiary ID.", "INVALID_ID"));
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
            Beneficiary beneficiary = JsonUtil.fromJson(reader, Beneficiary.class);
            if (beneficiary == null || beneficiary.getBeneficiaryName() == null || beneficiary.getBeneficiaryName().trim().isEmpty()) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                        ApiResponse.error("Beneficiary name is required.", "VALIDATION_ERROR"));
                return;
            }

            int currentUserId = getCurrentUserId(request);
            int generatedId = beneficiaryService.addBeneficiary(beneficiary, currentUserId);
            beneficiary.setBeneficiaryId(generatedId);

            JsonUtil.sendResponse(response, HttpServletResponse.SC_CREATED,
                    ApiResponse.ok("Beneficiary added successfully.", beneficiary));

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
            Beneficiary beneficiary = JsonUtil.fromJson(reader, Beneficiary.class);
            if (beneficiary == null || beneficiary.getBeneficiaryId() <= 0) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                        ApiResponse.error("Valid beneficiary ID is required for update.", "VALIDATION_ERROR"));
                return;
            }

            int currentUserId = getCurrentUserId(request);
            boolean updated = beneficiaryService.updateBeneficiary(beneficiary, currentUserId);
            if (updated) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_OK,
                        ApiResponse.ok("Beneficiary updated successfully.", beneficiary));
            } else {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_NOT_FOUND,
                        ApiResponse.error("Beneficiary not found.", "NOT_FOUND"));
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
                    ApiResponse.error("Beneficiary ID parameter is required.", "MISSING_PARAM"));
            return;
        }

        try {
            int beneficiaryId = Integer.parseInt(idParam.trim());
            int currentUserId = getCurrentUserId(request);
            boolean deleted = beneficiaryService.deleteBeneficiary(beneficiaryId, currentUserId);
            if (deleted) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_OK,
                        ApiResponse.ok("Beneficiary deleted successfully.", null));
            } else {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_NOT_FOUND,
                        ApiResponse.error("Beneficiary not found.", "NOT_FOUND"));
            }

        } catch (IllegalStateException e) {
            JsonUtil.sendResponse(response, HttpServletResponse.SC_CONFLICT,
                    ApiResponse.error(e.getMessage(), "INTEGRITY_VIOLATION"));
        } catch (NumberFormatException e) {
            JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiResponse.error("Invalid beneficiary ID.", "INVALID_ID"));
        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ApiResponse.error("Database error: " + e.getMessage(), "DB_ERROR"));
        }
    }
}
