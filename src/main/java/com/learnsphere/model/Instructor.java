package com.learnsphere.model;

import java.util.Set;

/**
 * Course creator role capable of authoring curricula, publishing courses,
 * grading assignments, and reviewing cohort analytics.
 */
public class Instructor extends User {

    private static final Set<String> PERMISSIONS = Set.of(
            "COURSE_CREATE",
            "COURSE_EDIT",
            "COURSE_PUBLISH",
            "QUIZ_MANAGE",
            "ASSIGNMENT_GRADE",
            "DISCUSSION_MODERATE",
            "GRADEBOOK_EXPORT",
            "LESSON_VIEW"
    );

    @Override
    public RoleType getRoleType() {
        return RoleType.INSTRUCTOR;
    }

    @Override
    public String getDashboardPath() {
        return "/instructor/dashboard";
    }

    @Override
    public Set<String> getPermissions() {
        return PERMISSIONS;
    }
}
