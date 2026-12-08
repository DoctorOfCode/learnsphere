package com.learnsphere.model;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

/**
 * Abstract base domain entity representing an authenticated LearnSphere user.
 * Subclasses ({@link Student}, {@link Instructor}, {@link Admin}) override
 * dashboard routing and role permission sets via polymorphism.
 */
public abstract class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private String fullName;
    private String email;
    private String passwordHash;
    private String avatarUrl;
    private String headline;
    private String bio;
    private int currentStreak;
    private int longestStreak;
    private LocalDate lastStudyDate;
    private boolean active = true;
    private Instant createdAt;

    public abstract RoleType getRoleType();

    public abstract String getDashboardPath();

    public abstract Set<String> getPermissions();

    public boolean hasPermission(String permission) {
        return getPermissions().contains(permission);
    }

    public String getRoleName() {
        return getRoleType().name();
    }

    public String getInitials() {
        if (fullName == null || fullName.isBlank()) {
            return "LS";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public int getLongestStreak() {
        return longestStreak;
    }

    public void setLongestStreak(int longestStreak) {
        this.longestStreak = longestStreak;
    }

    public LocalDate getLastStudyDate() {
        return lastStudyDate;
    }

    public void setLastStudyDate(LocalDate lastStudyDate) {
        this.lastStudyDate = lastStudyDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
