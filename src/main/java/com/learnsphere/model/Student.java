package com.learnsphere.model;

import java.util.Set;

/**
 * Learner role capable of enrolling in courses, tracking progress, taking quizzes,
 * submitting assignments, posting discussions, and earning certificates.
 */
public class Student extends User {

    private static final Set<String> PERMISSIONS = Set.of(
            "COURSE_ENROLL",
            "LESSON_VIEW",
            "QUIZ_ATTEMPT",
            "ASSIGNMENT_SUBMIT",
            "REVIEW_WRITE",
            "DISCUSSION_POST",
            "CERTIFICATE_DOWNLOAD",
            "WISHLIST_MANAGE"
    );

    @Override
    public RoleType getRoleType() {
        return RoleType.STUDENT;
    }

    @Override
    public String getDashboardPath() {
        return "/student/dashboard";
    }

    @Override
    public Set<String> getPermissions() {
        return PERMISSIONS;
    }
}
