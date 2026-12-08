package com.learnsphere.service;

import com.learnsphere.dao.BadgeDAO;
import com.learnsphere.dao.DiscussionDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.dao.UserDAO;
import com.learnsphere.model.Badge;
import com.learnsphere.model.EnrollmentStatus;
import com.learnsphere.model.Notification;
import com.learnsphere.model.NotificationType;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.User;
import com.learnsphere.model.UserBadge;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Manages learning streaks, achievement badge evaluation, and learner leaderboards.
 */
public class GamificationService {

    private final UserDAO userDAO;
    private final BadgeDAO badgeDAO;
    private final EnrollmentDAO enrollmentDAO;
    private final DiscussionDAO discussionDAO;
    private final NotificationDispatcher dispatcher;

    public GamificationService(UserDAO userDAO, BadgeDAO badgeDAO, EnrollmentDAO enrollmentDAO,
                               DiscussionDAO discussionDAO, NotificationDispatcher dispatcher) {
        this.userDAO = userDAO;
        this.badgeDAO = badgeDAO;
        this.enrollmentDAO = enrollmentDAO;
        this.discussionDAO = discussionDAO;
        this.dispatcher = dispatcher;
    }

    /**
     * Updates the learner's consecutive-day streak and evaluates streak badges.
     */
    public User recordStudyActivity(User user) {
        LocalDate today = LocalDate.now();
        LocalDate last = user.getLastStudyDate();
        int current = user.getCurrentStreak();
        int longest = user.getLongestStreak();

        if (last == null) {
            current = 1;
        } else if (last.equals(today)) {
            if (current == 0) {
                current = 1;
            }
        } else if (last.equals(today.minusDays(1))) {
            current += 1;
        } else {
            current = 1;
        }

        longest = Math.max(longest, current);
        user.setCurrentStreak(current);
        user.setLongestStreak(longest);
        user.setLastStudyDate(today);
        userDAO.updateStreak(user.getId(), current, longest, today);

        evaluateBadges(user.getId(), null);
        return user;
    }

    /**
     * Checks all badge criteria for a user and awards any newly unlocked badges.
     */
    public void evaluateBadges(long userId, Double latestQuizPercentage) {
        User user = userDAO.findById(userId).orElse(null);
        if (user == null) {
            return;
        }
        List<Badge> allBadges = badgeDAO.findAllBadges();
        long completedCourses = enrollmentDAO.findByStudent(userId).stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.COMPLETED)
                .count();
        int discussionCount = discussionDAO.countByUser(userId);

        for (Badge badge : allBadges) {
            boolean eligible = switch (badge.getCriteriaType()) {
                case "COURSES_COMPLETED" -> completedCourses >= badge.getCriteriaThreshold();
                case "STREAK_DAYS" -> user.getCurrentStreak() >= badge.getCriteriaThreshold();
                case "QUIZ_ACE" -> latestQuizPercentage != null && latestQuizPercentage >= badge.getCriteriaThreshold();
                case "DISCUSSIONS_POSTED" -> discussionCount >= badge.getCriteriaThreshold();
                default -> false;
            };
            if (eligible && badgeDAO.awardBadgeIfAbsent(userId, badge.getId())) {
                dispatcher.publish(new Notification(
                        userId,
                        "Badge Unlocked: " + badge.getName(),
                        badge.getDescription(),
                        NotificationType.BADGE,
                        "/student/dashboard"
                ));
            }
        }
    }

    public List<UserBadge> getUserBadges(long userId) {
        return badgeDAO.findUserBadges(userId);
    }

    /**
     * Returns top learners ranked by current streak and longest streak using Java Streams + Comparator.
     */
    public List<User> getTopStreakLeaderboard(int limit) {
        return userDAO.findByRole(RoleType.STUDENT).stream()
                .filter(User::isActive)
                .sorted(Comparator.comparingInt(User::getCurrentStreak).reversed()
                        .thenComparing(Comparator.comparingInt(User::getLongestStreak).reversed())
                        .thenComparing(User::getFullName))
                .limit(Math.max(1, limit))
                .toList();
    }
}
