package com.givetrack.service;

import java.sql.SQLException;
import com.givetrack.dao.AdminDAO;
import com.givetrack.dao.UserDAO;
import com.givetrack.model.Admin;
import com.givetrack.model.AppUser;
import com.givetrack.model.Role;
import com.givetrack.util.PasswordUtil;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();
    private final AdminDAO adminDAO = new AdminDAO();

    public AppUser authenticate(String email, String password) throws SQLException {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return null;
        }

        String cleanEmail = email.trim();

        // 1. Authenticate against app_user table
        AppUser user = userDAO.authenticate(cleanEmail, password);
        if (user != null) {
            return user;
        }

        // 2. Check admin table for fallback
        Admin admin = adminDAO.findByEmail(cleanEmail);
        if (admin != null) {
            if (PasswordUtil.checkPassword(password, admin.getPasswordHash())) {
                AppUser adminUser = new AppUser();
                adminUser.setUserId(admin.getAdminId());
                adminUser.setUsername(admin.getAdminName());
                adminUser.setEmail(admin.getEmail());
                adminUser.setRole(Role.ADMIN);
                adminUser.setActive(true);
                adminUser.setCreatedAt(admin.getCreatedAt());
                return adminUser;
            }
        }

        return null;
    }

    public AppUser getUserById(int userId) throws SQLException {
        return userDAO.findById(userId);
    }
}
