package org.app.itassetmanagementsystem.util.constants;

public final class TestConstants {

    private TestConstants() {
    }

    // ==========================================================
    // Admin
    // ==========================================================

    public static final String ADMIN_EMAIL = "admin@itasset.com";
    public static final String ADMIN_PASSWORD = "Admin@123";
    public static final String ADMIN_CODE = "ADMIN001";
    public static final String ADMIN_FIRST_NAME = "System";
    public static final String ADMIN_LAST_NAME = "Administrator";
    public static final String ADMIN_DESIGNATION = "System Administrator";

    // ==========================================================
    // Manager
    // ==========================================================

    public static final String MANAGER_EMAIL = "rahul@company.com";
    public static final String MANAGER_PASSWORD = "Manager@123";
    public static final String MANAGER_CODE = "MGR001";
    public static final String MANAGER_FIRST_NAME = "Rahul";
    public static final String MANAGER_LAST_NAME = "Sharma";
    public static final String MANAGER_DESIGNATION = "IT Manager";

    // ==========================================================
    // Employee
    // ==========================================================

    public static final String EMPLOYEE_EMAIL = "amit@company.com";
    public static final String EMPLOYEE_PASSWORD = "Employee@123";
    public static final String EMPLOYEE_CODE = "EMP001";
    public static final String EMPLOYEE_FIRST_NAME = "Amit";
    public static final String EMPLOYEE_LAST_NAME = "Kumar";
    public static final String EMPLOYEE_DESIGNATION = "Software Engineer";

    // ==========================================================
    // Common
    // ==========================================================

    public static final String IT_DEPARTMENT = "IT";

    public static final String AUTHORIZATION = "Authorization";
    public static final String BEARER = "Bearer ";

    // ==========================================================
    // Asset
    // ==========================================================

    public static final String ASSET_CODE = "AST001";
    public static final String ASSET_NAME = "Dell Latitude 5440";
    public static final String ASSET_BRAND = "Dell";
    public static final String ASSET_MODEL = "Latitude 5440";
    public static final String SERIAL_NUMBER = "DL5440001";
    public static final String LOCATION = "Bangalore";
    public static final String ASSET_CONDITION = "Excellent";

    // ==========================================================
    // Request Reasons
    // ==========================================================

    public static final String NEW_ASSET_REASON =
            "Need a laptop for project development.";

    public static final String RETURN_REASON =
            "Employee is leaving the organization.";

    public static final String REPAIR_REASON =
            "Laptop screen is damaged.";

    public static final String REPLACEMENT_REASON =
            "Current laptop cannot be repaired.";

    // ==========================================================
    // Manager Comments
    // ==========================================================

    public static final String APPROVAL_COMMENT =
            "Approved. Proceed.";

    public static final String REJECTION_COMMENT =
            "Request rejected due to insufficient justification.";

    // ==========================================================
    // Assignment
    // ==========================================================

    public static final String ASSIGNED_BY = "System Administrator";

    public static final String ASSIGNMENT_COMMENT =
            "Asset assigned successfully.";

    public static final String REPLACEMENT_COMMENT =
            "Replacement asset assigned.";
}