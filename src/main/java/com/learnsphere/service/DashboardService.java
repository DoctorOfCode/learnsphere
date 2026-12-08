package com.learnsphere.service;

import com.learnsphere.dao.AnalyticsDAO;
import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.UserDAO;
import com.learnsphere.model.Certificate;
import com.learnsphere.model.Course;
import com.learnsphere.model.Enrollment;
import com.learnsphere.model.QuizAttempt;
import com.learnsphere.model.Submission;
import com.learnsphere.model.User;
import com.learnsphere.model.UserBadge;
import com.learnsphere.util.JsonUtil;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Aggregates role-specific metrics, study charts, and leaderboard insights
 * for Student, Instructor, and Admin dashboards.
 */
public class DashboardService {

    private final EnrollmentService enrollmentService;
    private final LearningService learningService;
    private final QuizService quizService;
    private final AssignmentService assignmentService;
    private final CertificateService certificateService;
    private final GamificationService gamificationService;
    private final RecommendationService recommendationService;
    private final CourseService courseService;
    private final UserDAO userDAO;
    private final CourseDAO courseDAO;
    private final AnalyticsDAO analyticsDAO;

    public DashboardService(EnrollmentService enrollmentService, LearningService learningService,
                            QuizService quizService, AssignmentService assignmentService,
                            CertificateService certificateService, GamificationService gamificationService,
                            RecommendationService recommendationService, CourseService courseService,
                            UserDAO userDAO, CourseDAO courseDAO, AnalyticsDAO analyticsDAO) {
        this.enrollmentService = enrollmentService;
        this.learningService = learningService;
        this.quizService = quizService;
        this.assignmentService = assignmentService;
        this.certificateService = certificateService;
        this.gamificationService = gamificationService;
        this.recommendationService = recommendationService;
        this.courseService = courseService;
        this.userDAO = userDAO;
        this.courseDAO = courseDAO;
        this.analyticsDAO = analyticsDAO;
    }

    public StudentDashboardData getStudentDashboard(User student) {
        List<Enrollment> enrollments = enrollmentService.getStudentEnrollments(student.getId());
        Optional<Enrollment> resumeCourse = enrollmentService.findResumeLearningCourse(student.getId());
        Map<LocalDate, Integer> studyTimeline = learningService.getStudyTimeline(student.getId(), 7);
        List<UserBadge> badges = gamificationService.getUserBadges(student.getId());
        List<Certificate> certificates = certificateService.getStudentCertificates(student.getId());
        List<QuizAttempt> quizAttempts = quizService.getAllStudentAttempts(student.getId());
        List<Submission> submissions = assignmentService.getStudentSubmissions(student.getId());
        List<Course> recommendations = recommendationService.recommendForStudent(student.getId(), 3);
        List<User> leaderboard = gamificationService.getTopStreakLeaderboard(5);
        return new StudentDashboardData(enrollments, resumeCourse.orElse(null), studyTimeline,
                badges, certificates, quizAttempts, submissions, recommendations, leaderboard);
    }

    public InstructorDashboardData getInstructorDashboard(User instructor) {
        List<Course> courses = courseService.getInstructorCourses(instructor.getId());
        List<Submission> submissions = assignmentService.getInstructorSubmissions(instructor.getId());
        Map<String, Double> quizAverages = analyticsDAO.averageQuizScoreByCourse(instructor.getId());
        double estimatedRevenue = analyticsDAO.estimatedInstructorRevenue(instructor.getId());
        int totalStudents = courses.stream().mapToInt(Course::getEnrolledCount).sum();
        long pendingGrading = submissions.stream()
                .filter(s -> s.getScore() == null)
                .count();
        return new InstructorDashboardData(courses, submissions, quizAverages,
                estimatedRevenue, totalStudents, pendingGrading);
    }

    public AdminDashboardData getAdminDashboard(int activeSessionCount) {
        long totalUsers = userDAO.countAll();
        long publishedCourses = courseDAO.countPublished();
        long totalEnrollments = analyticsDAO.countTotalEnrollments();
        long certificatesIssued = analyticsDAO.countCertificatesIssued();
        Map<String, Long> usersByRole = analyticsDAO.countUsersByRole();
        Map<String, Long> coursesByCategory = analyticsDAO.countCoursesByCategory();
        Map<String, Long> enrollments7d = analyticsDAO.countEnrollmentsLast7Days();
        List<User> users = userDAO.findAll();
        List<Course> courses = courseDAO.findAllForAdmin();
        return new AdminDashboardData(totalUsers, publishedCourses, totalEnrollments, certificatesIssued,
                activeSessionCount, usersByRole, coursesByCategory, enrollments7d, users, courses);
    }

    /**
     * Student dashboard projection providing standard JavaBean getters for Jakarta EL 5.0 compatibility.
     */
    public record StudentDashboardData(
            List<Enrollment> enrollments,
            Enrollment resumeCourse,
            Map<LocalDate, Integer> studyTimeline,
            List<UserBadge> badges,
            List<Certificate> certificates,
            List<QuizAttempt> quizAttempts,
            List<Submission> submissions,
            List<Course> recommendations,
            List<User> leaderboard) {

        public List<Enrollment> getEnrollments() {
            return enrollments;
        }

        public Enrollment getResumeCourse() {
            return resumeCourse;
        }

        public Map<LocalDate, Integer> getStudyTimeline() {
            return studyTimeline;
        }

        public List<UserBadge> getBadges() {
            return badges;
        }

        public List<Certificate> getCertificates() {
            return certificates;
        }

        public List<QuizAttempt> getQuizAttempts() {
            return quizAttempts;
        }

        public List<Submission> getSubmissions() {
            return submissions;
        }

        public List<Course> getRecommendations() {
            return recommendations;
        }

        public List<User> getLeaderboard() {
            return leaderboard;
        }

        public String getStudyLabelsJson() {
            return JsonUtil.toJson(studyTimeline.keySet().stream().map(LocalDate::toString).toList());
        }

        public String getStudyValuesJson() {
            return JsonUtil.toJson(studyTimeline.values());
        }
    }

    /**
     * Instructor dashboard projection providing standard JavaBean getters for Jakarta EL 5.0 compatibility.
     */
    public record InstructorDashboardData(
            List<Course> courses,
            List<Submission> submissions,
            Map<String, Double> quizAveragesByCourse,
            double estimatedRevenue,
            int totalStudents,
            long pendingGradingCount) {

        public List<Course> getCourses() {
            return courses;
        }

        public List<Submission> getSubmissions() {
            return submissions;
        }

        public Map<String, Double> getQuizAveragesByCourse() {
            return quizAveragesByCourse;
        }

        public double getEstimatedRevenue() {
            return estimatedRevenue;
        }

        public int getTotalStudents() {
            return totalStudents;
        }

        public long getPendingGradingCount() {
            return pendingGradingCount;
        }

        public String getQuizLabelsJson() {
            return JsonUtil.toJson(quizAveragesByCourse.keySet());
        }

        public String getQuizValuesJson() {
            return JsonUtil.toJson(quizAveragesByCourse.values());
        }
    }

    /**
     * Admin dashboard projection providing standard JavaBean getters for Jakarta EL 5.0 compatibility.
     */
    public record AdminDashboardData(
            long totalUsers,
            long publishedCourses,
            long totalEnrollments,
            long certificatesIssued,
            int activeSessions,
            Map<String, Long> usersByRole,
            Map<String, Long> coursesByCategory,
            Map<String, Long> enrollmentsLast7Days,
            List<User> users,
            List<Course> courses) {

        public long getTotalUsers() {
            return totalUsers;
        }

        public long getPublishedCourses() {
            return publishedCourses;
        }

        public long getTotalEnrollments() {
            return totalEnrollments;
        }

        public long getCertificatesIssued() {
            return certificatesIssued;
        }

        public int getActiveSessions() {
            return activeSessions;
        }

        public Map<String, Long> getUsersByRole() {
            return usersByRole;
        }

        public Map<String, Long> getCoursesByCategory() {
            return coursesByCategory;
        }

        public Map<String, Long> getEnrollmentsLast7Days() {
            return enrollmentsLast7Days;
        }

        public List<User> getUsers() {
            return users;
        }

        public List<Course> getCourses() {
            return courses;
        }

        public String getEnrollLabelsJson() {
            return JsonUtil.toJson(enrollmentsLast7Days.keySet());
        }

        public String getEnrollValuesJson() {
            return JsonUtil.toJson(enrollmentsLast7Days.values());
        }

        public String getCategoryLabelsJson() {
            return JsonUtil.toJson(coursesByCategory.keySet());
        }

        public String getCategoryValuesJson() {
            return JsonUtil.toJson(coursesByCategory.values());
        }
    }
}
