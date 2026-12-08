package com.learnsphere.config;

import com.learnsphere.dao.AnalyticsDAO;
import com.learnsphere.dao.AssignmentDAO;
import com.learnsphere.dao.BadgeDAO;
import com.learnsphere.dao.CategoryDAO;
import com.learnsphere.dao.CertificateDAO;
import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.DiscussionDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.dao.LessonDAO;
import com.learnsphere.dao.LessonProgressDAO;
import com.learnsphere.dao.NotificationDAO;
import com.learnsphere.dao.QuizDAO;
import com.learnsphere.dao.ReviewDAO;
import com.learnsphere.dao.SectionDAO;
import com.learnsphere.dao.StudyLogDAO;
import com.learnsphere.dao.TokenDAO;
import com.learnsphere.dao.UserDAO;
import com.learnsphere.dao.WishlistDAO;
import com.learnsphere.dao.impl.JdbcAnalyticsDAO;
import com.learnsphere.dao.impl.JdbcAssignmentDAO;
import com.learnsphere.dao.impl.JdbcBadgeDAO;
import com.learnsphere.dao.impl.JdbcCategoryDAO;
import com.learnsphere.dao.impl.JdbcCertificateDAO;
import com.learnsphere.dao.impl.JdbcCourseDAO;
import com.learnsphere.dao.impl.JdbcDiscussionDAO;
import com.learnsphere.dao.impl.JdbcEnrollmentDAO;
import com.learnsphere.dao.impl.JdbcLessonDAO;
import com.learnsphere.dao.impl.JdbcLessonProgressDAO;
import com.learnsphere.dao.impl.JdbcNotificationDAO;
import com.learnsphere.dao.impl.JdbcQuizDAO;
import com.learnsphere.dao.impl.JdbcReviewDAO;
import com.learnsphere.dao.impl.JdbcSectionDAO;
import com.learnsphere.dao.impl.JdbcStudyLogDAO;
import com.learnsphere.dao.impl.JdbcTokenDAO;
import com.learnsphere.dao.impl.JdbcUserDAO;
import com.learnsphere.dao.impl.JdbcWishlistDAO;
import com.learnsphere.service.AssignmentService;
import com.learnsphere.service.AuthService;
import com.learnsphere.service.CacheManager;
import com.learnsphere.service.CertificateService;
import com.learnsphere.service.CourseService;
import com.learnsphere.service.DashboardService;
import com.learnsphere.service.DiscussionService;
import com.learnsphere.service.EnrollmentSeatManager;
import com.learnsphere.service.EnrollmentService;
import com.learnsphere.service.ExportService;
import com.learnsphere.service.GamificationService;
import com.learnsphere.service.LearningService;
import com.learnsphere.service.MaintenanceScheduler;
import com.learnsphere.service.NotificationDispatcher;
import com.learnsphere.service.NotificationService;
import com.learnsphere.service.QuizService;
import com.learnsphere.service.RecommendationService;
import com.learnsphere.service.ReviewService;
import com.learnsphere.service.WishlistService;
import jakarta.servlet.ServletContext;

/**
 * Lightweight dependency wiring registry stored on {@link ServletContext}.
 * Eliminates container-framework overhead while preserving clean constructor injection.
 */
public final class ServiceRegistry {

    public static final String CONTEXT_ATTR = "learnSphereServices";

    private final AppConfig config;
    private final CacheManager cacheManager;
    private final EnrollmentSeatManager seatManager;
    private final NotificationDispatcher notificationDispatcher;
    private final MaintenanceScheduler maintenanceScheduler;

    private final AuthService authService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final GamificationService gamificationService;
    private final CertificateService certificateService;
    private final LearningService learningService;
    private final QuizService quizService;
    private final AssignmentService assignmentService;
    private final ReviewService reviewService;
    private final WishlistService wishlistService;
    private final NotificationService notificationService;
    private final DiscussionService discussionService;
    private final RecommendationService recommendationService;
    private final DashboardService dashboardService;
    private final ExportService exportService;

    public ServiceRegistry(AppConfig config) {
        this.config = config;

        UserDAO userDAO = new JdbcUserDAO();
        CourseDAO courseDAO = new JdbcCourseDAO();
        CategoryDAO categoryDAO = new JdbcCategoryDAO();
        SectionDAO sectionDAO = new JdbcSectionDAO();
        LessonDAO lessonDAO = new JdbcLessonDAO();
        EnrollmentDAO enrollmentDAO = new JdbcEnrollmentDAO();
        LessonProgressDAO progressDAO = new JdbcLessonProgressDAO();
        QuizDAO quizDAO = new JdbcQuizDAO();
        AssignmentDAO assignmentDAO = new JdbcAssignmentDAO();
        ReviewDAO reviewDAO = new JdbcReviewDAO();
        WishlistDAO wishlistDAO = new JdbcWishlistDAO();
        NotificationDAO notificationDAO = new JdbcNotificationDAO();
        DiscussionDAO discussionDAO = new JdbcDiscussionDAO();
        CertificateDAO certificateDAO = new JdbcCertificateDAO();
        BadgeDAO badgeDAO = new JdbcBadgeDAO();
        TokenDAO tokenDAO = new JdbcTokenDAO();
        StudyLogDAO studyLogDAO = new JdbcStudyLogDAO();
        AnalyticsDAO analyticsDAO = new JdbcAnalyticsDAO();

        this.cacheManager = new CacheManager(config.getCacheMaxCourseEntries(), config.getCacheTtlSeconds());
        this.seatManager = new EnrollmentSeatManager();
        this.notificationDispatcher = new NotificationDispatcher(notificationDAO);
        this.maintenanceScheduler = new MaintenanceScheduler(tokenDAO, cacheManager);

        this.authService = new AuthService(userDAO, tokenDAO, notificationDispatcher, config);
        this.courseService = new CourseService(courseDAO, categoryDAO, sectionDAO, lessonDAO, cacheManager);
        this.enrollmentService = new EnrollmentService(enrollmentDAO, courseDAO, seatManager, cacheManager, notificationDispatcher);
        this.gamificationService = new GamificationService(userDAO, badgeDAO, enrollmentDAO, discussionDAO, notificationDispatcher);
        this.certificateService = new CertificateService(certificateDAO, enrollmentDAO, notificationDispatcher);
        this.learningService = new LearningService(courseService, enrollmentDAO, lessonDAO, progressDAO,
                studyLogDAO, certificateService, gamificationService);
        this.quizService = new QuizService(quizDAO, courseDAO, enrollmentDAO, gamificationService, notificationDispatcher);
        this.assignmentService = new AssignmentService(assignmentDAO, courseDAO, enrollmentDAO, notificationDispatcher);
        this.reviewService = new ReviewService(reviewDAO, enrollmentDAO, courseDAO, cacheManager);
        this.wishlistService = new WishlistService(wishlistDAO);
        this.notificationService = new NotificationService(notificationDAO);
        this.discussionService = new DiscussionService(discussionDAO, courseDAO, notificationDispatcher, gamificationService);
        this.recommendationService = new RecommendationService(courseDAO, enrollmentDAO);
        this.dashboardService = new DashboardService(enrollmentService, learningService, quizService,
                assignmentService, certificateService, gamificationService, recommendationService,
                courseService, userDAO, courseDAO, analyticsDAO);
        this.exportService = new ExportService(courseDAO, quizDAO, assignmentDAO);

        try {
            this.seatManager.initializeCounts(enrollmentDAO.countAllByCourse());
        } catch (Exception ignored) {
            // Seat counts lazily initialize if DB is still starting up
        }
    }

    public static ServiceRegistry from(ServletContext context) {
        return (ServiceRegistry) context.getAttribute(CONTEXT_ATTR);
    }

    public AppConfig getConfig() {
        return config;
    }

    public CacheManager getCacheManager() {
        return cacheManager;
    }

    public EnrollmentSeatManager getSeatManager() {
        return seatManager;
    }

    public NotificationDispatcher getNotificationDispatcher() {
        return notificationDispatcher;
    }

    public MaintenanceScheduler getMaintenanceScheduler() {
        return maintenanceScheduler;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public CourseService getCourseService() {
        return courseService;
    }

    public EnrollmentService getEnrollmentService() {
        return enrollmentService;
    }

    public GamificationService getGamificationService() {
        return gamificationService;
    }

    public CertificateService getCertificateService() {
        return certificateService;
    }

    public LearningService getLearningService() {
        return learningService;
    }

    public QuizService getQuizService() {
        return quizService;
    }

    public AssignmentService getAssignmentService() {
        return assignmentService;
    }

    public ReviewService getReviewService() {
        return reviewService;
    }

    public WishlistService getWishlistService() {
        return wishlistService;
    }

    public NotificationService getNotificationService() {
        return notificationService;
    }

    public DiscussionService getDiscussionService() {
        return discussionService;
    }

    public RecommendationService getRecommendationService() {
        return recommendationService;
    }

    public DashboardService getDashboardService() {
        return dashboardService;
    }

    public ExportService getExportService() {
        return exportService;
    }
}
