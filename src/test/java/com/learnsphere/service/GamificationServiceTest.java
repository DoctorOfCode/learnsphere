package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.learnsphere.dao.BadgeDAO;
import com.learnsphere.dao.DiscussionDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.dao.UserDAO;
import com.learnsphere.model.Badge;
import com.learnsphere.model.Notification;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.Student;
import com.learnsphere.model.User;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GamificationServiceTest {

    @Mock private UserDAO userDAO;
    @Mock private BadgeDAO badgeDAO;
    @Mock private EnrollmentDAO enrollmentDAO;
    @Mock private DiscussionDAO discussionDAO;
    @Mock private NotificationDispatcher dispatcher;

    private GamificationService gamificationService;

    @BeforeEach
    void setUp() {
        gamificationService = new GamificationService(userDAO, badgeDAO, enrollmentDAO, discussionDAO, dispatcher);
    }

    @Test
    void incrementsConsecutiveStreakAndResetsAfterGap() {
        Student student = new Student();
        student.setId(6L);
        student.setCurrentStreak(6);
        student.setLongestStreak(6);
        student.setLastStudyDate(LocalDate.now().minusDays(1));

        Badge streakBadge = new Badge();
        streakBadge.setId(2L);
        streakBadge.setName("7-Day Momentum");
        streakBadge.setDescription("7 days");
        streakBadge.setCriteriaType("STREAK_DAYS");
        streakBadge.setCriteriaThreshold(7);

        when(userDAO.findById(6L)).thenReturn(Optional.of(student));
        when(badgeDAO.findAllBadges()).thenReturn(List.of(streakBadge));
        when(enrollmentDAO.findByStudent(6L)).thenReturn(List.of());
        when(discussionDAO.countByUser(6L)).thenReturn(0);
        when(badgeDAO.awardBadgeIfAbsent(6L, 2L)).thenReturn(true);

        User updated = gamificationService.recordStudyActivity(student);
        assertEquals(7, updated.getCurrentStreak());
        assertEquals(7, updated.getLongestStreak());
        verify(dispatcher).publish(any(Notification.class));

        // Missed 3 days resets streak to 1 while preserving longestStreak
        updated.setLastStudyDate(LocalDate.now().minusDays(3));
        gamificationService.recordStudyActivity(updated);
        assertEquals(1, updated.getCurrentStreak());
        assertEquals(7, updated.getLongestStreak());
    }

    @Test
    void ordersLeaderboardByCurrentThenLongestStreak() {
        Student s1 = new Student();
        s1.setFullName("Alex");
        s1.setCurrentStreak(4);
        s1.setLongestStreak(10);

        Student s2 = new Student();
        s2.setFullName("Maya");
        s2.setCurrentStreak(7);
        s2.setLongestStreak(7);

        when(userDAO.findByRole(RoleType.STUDENT)).thenReturn(List.of(s1, s2));

        List<User> top = gamificationService.getTopStreakLeaderboard(2);
        assertEquals("Maya", top.get(0).getFullName());
        assertEquals("Alex", top.get(1).getFullName());
    }
}
