package com.learnsphere.dao;

import com.learnsphere.model.RoleType;
import com.learnsphere.model.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for {@link User} entities across all roles.
 */
public interface UserDAO extends Repository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByRole(RoleType roleType);

    void updateProfile(long userId, String fullName, String headline, String bio);

    void updatePasswordHash(long userId, String passwordHash);

    void updateActiveStatus(long userId, boolean active);

    void updateUserRole(long userId, RoleType roleType);

    void updateStreak(long userId, int currentStreak, int longestStreak, LocalDate lastStudyDate);

    long countAll();

    long countByRole(RoleType roleType);
}
