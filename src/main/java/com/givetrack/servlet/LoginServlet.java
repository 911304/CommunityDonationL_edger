package com.givetrack.servlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.givetrack.dto.ApiResponse;
import com.givetrack.dto.LoginRequestDTO;
import com.givetrack.model.AppUser;
import com.givetrack.service.AuthService;
import com.givetrack.util.JsonUtil;

@WebServlet(urlPatterns = {"/login", "/api/auth/login", "/api/auth/logout", "/api/auth/me"})
public class LoginServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        if (path.endsWith("/me")) {
            HttpSession session = request.getSession(false);
            AppUser user = (session != null) ? (AppUser) session.getAttribute("user") : null;
            if (user != null) {
                // Don't send password hash to client
                AppUser safeUser = new AppUser(
                    user.getUserId(),
                    user.getUsername(),
                    user.getEmail(),
                    null,
                    user.getRole(),
                    user.isActive(),
                    user.getCreatedAt()
                );
                JsonUtil.sendResponse(response, HttpServletResponse.SC_OK, ApiResponse.ok("Authenticated", safeUser));
            } else {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_UNAUTHORIZED,
                        ApiResponse.error("Not authenticated", "UNAUTHORIZED"));
            }
            return;
        }

        // Default redirect to index.html for browser GET /login
        response.sendRedirect(request.getContextPath() + "/index.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // 1. Handle Logout
        if (path.endsWith("/logout")) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            JsonUtil.sendResponse(response, HttpServletResponse.SC_OK, ApiResponse.ok("Logged out successfully", null));
            return;
        }

        // 2. Handle Login
        String email = null;
        String password = null;

        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase().contains("application/json")) {
            try (BufferedReader reader = request.getReader()) {
                LoginRequestDTO dto = JsonUtil.fromJson(reader, LoginRequestDTO.class);
                if (dto != null) {
                    email = dto.getEmail();
                    password = dto.getPassword();
                }
            } catch (Exception e) {
                // fallback to parameters
            }
        }

        if (email == null) {
            email = request.getParameter("email");
        }
        if (password == null) {
            password = request.getParameter("password");
        }

        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            JsonUtil.sendResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    ApiResponse.error("Please enter email and password.", "INVALID_INPUT"));
            return;
        }

        try {
            AppUser user = authService.authenticate(email.trim(), password.trim());
            if (user == null) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_UNAUTHORIZED,
                        ApiResponse.error("Invalid email or password.", "AUTH_FAILED"));
                return;
            }

            // Create new session
            HttpSession session = request.getSession(true);
            session.setAttribute("user", user);

            AppUser safeUser = new AppUser(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                null,
                user.getRole(),
                user.isActive(),
                user.getCreatedAt()
            );

            JsonUtil.sendResponse(response, HttpServletResponse.SC_OK,
                    ApiResponse.ok("Login successful!", safeUser));

        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ApiResponse.error("Database error during authentication: " + e.getMessage(), "DB_ERROR"));
        }
    }
}
