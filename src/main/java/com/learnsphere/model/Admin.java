package com.learnsphere.model;

import java.util.Set;

/**
 * Platform administrator role with full user governance, catalog moderation,
 * and system telemetry access.
 */
public class Admin extends User {

    private static final Set<String> PERMISSIONS = Set.of(
            "ADMIN_DASHBOARD",
            "USER_MANAGE",
            "COURSE_MODERATE",
            "COURSE_CREATE",
            "COURSE_EDIT",
            "ASSIGNMENT_GRADE",
            "DISCUSSION_MODERATE",
            "GRADEBOOK_EXPORT",
            "SYSTEM_SETTINGS"
    );

    @Override
    public RoleType getRoleType() {
        return RoleType.ADMIN;
    }

    @Override
    public String getDashboardPath() {
        return "/admin/dashboard";
    }

    @Override
    public Set<String> getPermissions() {
        return PERMISSIONS;
    }
}
