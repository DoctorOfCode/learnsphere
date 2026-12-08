package com.learnsphere.dao;

import com.learnsphere.model.Badge;
import com.learnsphere.model.UserBadge;
import java.util.List;

/**
 * Persistence contract for gamification {@link Badge} definitions and awards.
 */
public interface BadgeDAO {

    List<Badge> findAllBadges();

    List<UserBadge> findUserBadges(long userId);

    boolean awardBadgeIfAbsent(long userId, long badgeId);
}
