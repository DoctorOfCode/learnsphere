package com.learnsphere.model;

/**
 * Supported platform roles mapped to the {@code roles} table.
 */
public enum RoleType {
    ADMIN(1L, "Admin"),
    INSTRUCTOR(2L, "Instructor"),
    STUDENT(3L, "Student");

    private final long roleId;
    private final String displayName;

    RoleType(long roleId, String displayName) {
        this.roleId = roleId;
        this.displayName = displayName;
    }

    public long getRoleId() {
        return roleId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static RoleType fromName(String name) {
        if (name == null) {
            return STUDENT;
        }
        for (RoleType type : values()) {
            if (type.name().equalsIgnoreCase(name.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + name);
    }

    public static RoleType fromId(long id) {
        for (RoleType type : values()) {
            if (type.roleId == id) {
                return type;
            }
        }
        return STUDENT;
    }
}
