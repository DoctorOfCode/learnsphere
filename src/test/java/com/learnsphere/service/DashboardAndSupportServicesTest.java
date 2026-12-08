package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.learnsphere.dao.AnalyticsDAO;
import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.NotificationDAO;
import com.learnsphere.dao.UserDAO;
import com.learnsphere.dao.WishlistDAO;
import com.learnsphere.model.Notification;
import com.learnsphere.model.Student;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DashboardAndSupportServicesTest {

    @Mock private EnrollmentService enrollmentService;
    @Mock private LearningService learningService;
    @Mock private QuizService quizService;
    @Mock private AssignmentService assignmentService;
    @Mock private CertificateService certificateService;
    @Mock private GamificationService gamificationService;
    @Mock private RecommendationService recommendationService;
    @Mock private CourseService courseService;
    @Mock private UserDAO userDAO;
    @Mock private CourseDAO courseDAO;
    @Mock private AnalyticsDAO analyticsDAO;
    @Mock private WishlistDAO wishlistDAO;
    @Mock private NotificationDAO notificationDAO;

    @Test
    void buildsStudentAndAdminDashboardsAndSupportsWishlistAndNotifications() {
        DashboardService ds = new DashboardService(enrollmentService, learningService, quizService,
                assignmentService, certificateService, gamificationService, recommendationService,
                courseService, userDAO, courseDAO, analyticsDAO);

        Student student = new Student();
        student.setId(6L);
        when(enrollmentService.getStudentEnrollments(6L)).thenReturn(List.of());
        when(enrollmentService.findResumeLearningCourse(6L)).thenReturn(Optional.empty());
        when(learningService.getStudyTimeline(6L, 7)).thenReturn(Map.of(LocalDate.now(), 45));
        when(gamificationService.getUserBadges(6L)).thenReturn(List.of());
        when(certificateService.getStudentCertificates(6L)).thenReturn(List.of());
        when(quizService.getAllStudentAttempts(6L)).thenReturn(List.of());
        when(assignmentService.getStudentSubmissions(6L)).thenReturn(List.of());
        when(recommendationService.recommendForStudent(6L, 3)).thenReturn(List.of());
        when(gamificationService.getTopStreakLeaderboard(5)).thenReturn(List.of(student));

        DashboardService.StudentDashboardData sData = ds.getStudentDashboard(student);
        assertEquals(45, sData.studyTimeline().values().iterator().next());

        when(userDAO.countAll()).thenReturn(10L);
        when(courseDAO.countPublished()).thenReturn(8L);
        when(analyticsDAO.countTotalEnrollments()).thenReturn(9L);
        when(analyticsDAO.countCertificatesIssued()).thenReturn(2L);
        when(analyticsDAO.countUsersByRole()).thenReturn(Map.of("STUDENT", 5L));
        when(analyticsDAO.countCoursesByCategory()).thenReturn(Map.of("Programming", 2L));
        when(analyticsDAO.countEnrollmentsLast7Days()).thenReturn(Map.of("2026-10-10", 3L));

        DashboardService.AdminDashboardData aData = ds.getAdminDashboard(4);
        assertEquals(10L, aData.totalUsers());
        assertEquals(4, aData.activeSessions());

        WishlistService ws = new WishlistService(wishlistDAO);
        when(wishlistDAO.exists(6L, 1L)).thenReturn(false).thenReturn(true);
        assertTrue(ws.toggle(6L, 1L));
        verify(wishlistDAO).add(6L, 1L);
        assertFalse(ws.toggle(6L, 1L));
        verify(wishlistDAO).remove(6L, 1L);

        NotificationService ns = new NotificationService(notificationDAO);
        when(notificationDAO.findRecentByUser(6L, 10)).thenReturn(List.of(new Notification()));
        when(notificationDAO.countUnreadByUser(6L)).thenReturn(1);
        assertEquals(1, ns.getRecent(6L, 10).size());
        assertEquals(1, ns.getUnreadCount(6L));
        ns.markAllRead(6L);
        verify(notificationDAO).markAllAsRead(6L);
    }
}
