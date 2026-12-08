package com.learnsphere.model;

/**
 * Factory creating the concrete {@link User} subclass corresponding to a {@link RoleType}.
 */
public final class UserFactory {

    private UserFactory() {
    }

    public static User create(RoleType roleType) {
        if (roleType == null) {
            return new Student();
        }
        return switch (roleType) {
            case ADMIN -> new Admin();
            case INSTRUCTOR -> new Instructor();
            case STUDENT -> new Student();
        };
    }

    public static User createFromRoleName(String roleName) {
        return create(RoleType.fromName(roleName));
    }
}
