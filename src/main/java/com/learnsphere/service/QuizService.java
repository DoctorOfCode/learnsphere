package com.learnsphere.service;

import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.dao.QuizDAO;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.exception.EnrollmentException;
import com.learnsphere.exception.ResourceNotFoundException;
import com.learnsphere.exception.ValidationException;
import com.learnsphere.model.Course;
import com.learnsphere.model.Notification;
import com.learnsphere.model.NotificationType;
import com.learnsphere.model.Question;
import com.learnsphere.model.QuestionOption;
import com.learnsphere.model.Quiz;
import com.learnsphere.model.QuizAttempt;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.User;
import com.learnsphere.util.JsonUtil;
import com.learnsphere.util.ValidationUtil;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Manages quiz loading, server-side timer and attempt-limit enforcement,
 * strategy-based auto-grading, attempt history, and badge checks.
 */
public class QuizService {

    private static final long TIMER_GRACE_SECONDS = 30L;

    private final QuizDAO quizDAO;
    private final CourseDAO courseDAO;
    private final EnrollmentDAO enrollmentDAO;
    private final GamificationService gamificationService;
    private final NotificationDispatcher dispatcher;
    private final GradingStrategy standardStrategy = new StandardGradingStrategy();
    private final GradingStrategy penaltyStrategy = new PenaltyGradingStrategy();

    public QuizService(QuizDAO quizDAO, CourseDAO courseDAO, EnrollmentDAO enrollmentDAO,
                       GamificationService gamificationService, NotificationDispatcher dispatcher) {
        this.quizDAO = quizDAO;
        this.courseDAO = courseDAO;
        this.enrollmentDAO = enrollmentDAO;
        this.gamificationService = gamificationService;
        this.dispatcher = dispatcher;
    }

    public List<Quiz> getQuizzesByCourse(long courseId) {
        return quizDAO.findByCourseId(courseId);
    }

    public Quiz loadQuizForStudent(User student, long quizId) {
        Quiz quiz = quizDAO.findFullQuizById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found."));
        if (enrollmentDAO.findByStudentAndCourse(student.getId(), quiz.getCourseId()).isEmpty()) {
            throw new EnrollmentException("Enroll in this course before taking its quizzes.", 403);
        }
        return quiz;
    }

    public List<QuizAttempt> getStudentAttempts(long studentId, long quizId) {
        return quizDAO.findAttemptsByStudentAndQuiz(studentId, quizId);
    }

    public List<QuizAttempt> getAllStudentAttempts(long studentId) {
        return quizDAO.findAttemptsByStudent(studentId);
    }

    public List<QuizAttempt> getCourseAttempts(long courseId) {
        return quizDAO.findAttemptsByCourse(courseId);
    }

    /**
     * Evaluates a student's answers using the configured {@link GradingStrategy},
     * enforces server-side time limits and max attempts, persists {@link QuizAttempt},
     * and triggers badge evaluation.
     */
    public QuizAttempt submitQuiz(User student, long quizId, Map<Long, Long> answers, Instant startedAt) {
        Quiz quiz = loadQuizForStudent(student, quizId);
        if (startedAt == null) {
            throw new ValidationException("Quiz session has expired or was not started properly.");
        }
        Instant now = Instant.now();
        Instant deadline = startedAt.plusSeconds(quiz.getTimeLimitMinutes() * 60L + TIMER_GRACE_SECONDS);
        if (now.isAfter(deadline)) {
            throw new ValidationException("Quiz time limit (" + quiz.getTimeLimitMinutes() + " min) has expired.");
        }

        List<QuizAttempt> priorAttempts = quizDAO.findAttemptsByStudentAndQuiz(student.getId(), quizId);
        if (priorAttempts.size() >= quiz.getMaxAttempts()) {
            throw new ValidationException("Maximum attempts (" + quiz.getMaxAttempts() + ") reached for this quiz.");
        }

        GradingStrategy strategy = "PENALTY".equalsIgnoreCase(quiz.getGradingMode())
                ? penaltyStrategy
                : standardStrategy;

        GradingStrategy.GradeOutcome outcome = strategy.grade(quiz, answers == null ? Map.of() : answers);

        QuizAttempt attempt = new QuizAttempt();
        attempt.setQuizId(quizId);
        attempt.setStudentId(student.getId());
        attempt.setScorePoints(outcome.scorePoints());
        attempt.setTotalPoints(outcome.totalPoints());
        attempt.setPercentage(outcome.percentage());
        attempt.setPassed(outcome.passed());
        attempt.setAnswersJson(JsonUtil.toJson(answers == null ? Map.of() : answers));
        attempt.setStartedAt(startedAt);
        attempt.setSubmittedAt(now);
        attempt.setQuizTitle(quiz.getTitle());
        attempt.setStudentName(student.getFullName());
        attempt.setStudentEmail(student.getEmail());

        QuizAttempt saved = quizDAO.saveAttempt(attempt);

        dispatcher.publish(new Notification(
                student.getId(),
                "Quiz Graded: " + quiz.getTitle(),
                "You scored " + outcome.percentage() + "% (" + (outcome.passed() ? "Passed" : "Review recommended") + ").",
                NotificationType.GRADE,
                "/quiz?id=" + quizId
        ));
        gamificationService.evaluateBadges(student.getId(), outcome.percentage().doubleValue());
        return saved;
    }

    public Quiz createQuiz(User actor, long courseId, String title, String description, int timeLimitMinutes,
                           int passingPercent, int maxAttempts, String gradingMode) {
        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        verifyOwnership(actor, course);

        Quiz q = new Quiz();
        q.setCourseId(courseId);
        q.setTitle(ValidationUtil.requireNonBlank(title, "quizTitle", 180));
        q.setDescription(description == null ? "" : description.trim());
        q.setTimeLimitMinutes(Math.max(1, timeLimitMinutes));
        q.setPassingScorePercent(Math.max(1, Math.min(100, passingPercent)));
        q.setMaxAttempts(Math.max(1, maxAttempts));
        q.setGradingMode("PENALTY".equalsIgnoreCase(gradingMode) ? "PENALTY" : "STANDARD");
        return quizDAO.save(q);
    }

    public Question addQuestion(User actor, long courseId, long quizId, String questionText,
                                int points, String explanation, List<QuestionOption> options) {
        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        verifyOwnership(actor, course);

        Quiz quiz = quizDAO.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found."));
        if (quiz.getCourseId() != courseId) {
            throw new AuthenticationException("Quiz does not belong to this course.", 403);
        }
        if (options == null || options.size() < 2) {
            throw new ValidationException("A question must have at least two answer choices.");
        }

        int nextOrder = quizDAO.findFullQuizById(quizId)
                .map(existing -> existing.getQuestions().size() + 1)
                .orElse(1);
        Question q = new Question();
        q.setQuizId(quizId);
        q.setQuestionText(ValidationUtil.requireNonBlank(questionText, "questionText", 2000));
        q.setPoints(Math.max(1, points));
        q.setExplanation(explanation == null ? "" : explanation.trim());
        q.setSortOrder(nextOrder);
        return quizDAO.saveQuestionWithOptions(q, options);
    }

    private void verifyOwnership(User actor, Course course) {
        if (actor.getRoleType() != RoleType.ADMIN && course.getInstructorId() != actor.getId()) {
            throw new AuthenticationException("You do not have permission to modify quizzes for this course.", 403);
        }
    }
}
