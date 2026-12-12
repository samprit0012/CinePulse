package com.cinepulse.model.user;

public class AdminUser extends BaseUser {
    private final String department;

    public AdminUser(String userId, String displayName, String email, String passwordHash, String department) {
        super(userId, displayName, email, passwordHash);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String getRoleLabel() {
        return "Admin • " + department;
    }

    @Override
    public boolean canAccessAdminPanel() {
        return true;
    }
}
