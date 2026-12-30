package com.givetrack.filter;

import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.givetrack.dto.ApiResponse;
import com.givetrack.model.AppUser;
import com.givetrack.model.Role;
import com.givetrack.util.JsonUtil;

@WebFilter("/*")
public class SecurityFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        String path = uri.startsWith(contextPath) ? uri.substring(contextPath.length()) : uri;
        int matrixIdx = path.indexOf(';');
        if (matrixIdx >= 0) {
            path = path.substring(0, matrixIdx);
        }

        if (path.startsWith("/css/") || path.startsWith("/js/")) {
            chain.doFilter(req, res);
            return;
        }

        // Prevent caching of pages and API responses so protected views cannot be restored via browser history
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        if ("/dashboard.html".equals(path)) {
            HttpSession session = request.getSession(false);
            AppUser user = (session != null) ? (AppUser) session.getAttribute("user") : null;
            if (user == null) {
                response.sendRedirect(contextPath + "/index.html");
                return;
            }
            chain.doFilter(req, res);
            return;
        }

        if (!path.startsWith("/api/")) {
            chain.doFilter(req, res);
            return;
        }

        String method = request.getMethod().toUpperCase();

        // Allow public auth endpoints
        if (path.endsWith("/api/auth/login") || path.endsWith("/api/auth/logout")) {
            chain.doFilter(req, res);
            return;
        }

        // Check session
        HttpSession session = request.getSession(false);
        AppUser user = (session != null) ? (AppUser) session.getAttribute("user") : null;

        if (user == null) {
            JsonUtil.sendResponse(response, HttpServletResponse.SC_UNAUTHORIZED,
                    ApiResponse.error("Unauthorized: Please sign in.", "UNAUTHORIZED"));
            return;
        }

        // Role-Based Access Control (RBAC)
        Role role = user.getRole();
        if (role == null) {
            role = Role.VIEWER;
        }

        // 1. Audit logs are restricted to ADMIN
        if (path.contains("/api/audit-logs") && role != Role.ADMIN) {
            JsonUtil.sendResponse(response, HttpServletResponse.SC_FORBIDDEN,
                    ApiResponse.error("Access denied: Only Admins can view audit logs.", "FORBIDDEN"));
            return;
        }

        // 2. Modifying Donors (POST, PUT, DELETE) restricted to ADMIN and DONATION_MANAGER
        if (path.contains("/api/donors") && ("POST".equals(method) || "PUT".equals(method) || "DELETE".equals(method))) {
            if (role != Role.ADMIN && role != Role.DONATION_MANAGER) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_FORBIDDEN,
                        ApiResponse.error("Access denied: Insufficient permissions to modify donors.", "FORBIDDEN"));
                return;
            }
        }

        // 3. Modifying Beneficiaries (POST, PUT, DELETE) restricted to ADMIN and ALLOCATION_MANAGER
        if (path.contains("/api/beneficiaries") && ("POST".equals(method) || "PUT".equals(method) || "DELETE".equals(method))) {
            if (role != Role.ADMIN && role != Role.ALLOCATION_MANAGER) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_FORBIDDEN,
                        ApiResponse.error("Access denied: Insufficient permissions to modify beneficiaries.", "FORBIDDEN"));
                return;
            }
        }

        // 4. Recording Donations (POST) restricted to ADMIN and DONATION_MANAGER
        if (path.contains("/api/donations") && "POST".equals(method)) {
            if (role != Role.ADMIN && role != Role.DONATION_MANAGER) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_FORBIDDEN,
                        ApiResponse.error("Access denied: Insufficient permissions to record donations.", "FORBIDDEN"));
                return;
            }
        }

        // 5. Creating / Changing Allocations (POST, PUT) restricted to ADMIN and ALLOCATION_MANAGER
        if (path.contains("/api/allocations") && ("POST".equals(method) || "PUT".equals(method))) {
            if (role != Role.ADMIN && role != Role.ALLOCATION_MANAGER) {
                JsonUtil.sendResponse(response, HttpServletResponse.SC_FORBIDDEN,
                        ApiResponse.error("Access denied: Insufficient permissions to allocate funds.", "FORBIDDEN"));
                return;
            }
        }

        chain.doFilter(req, res);
    }

    @Override
    public void destroy() {}
}
