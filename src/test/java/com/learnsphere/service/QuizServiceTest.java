package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.dao.QuizDAO;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.exception.ValidationException;
import com.learnsphere.model.Course;
import com.learnsphere.model.Enrollment;
import com.learnsphere.model.Instructor;
import com.learnsphere.model.Question;
import com.learnsphere.model.QuestionOption;
import com.learnsphere.model.Quiz;
import com.learnsphere.model.QuizAttempt;
import com.learnsphere.model.Student;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock private QuizDAO quizDAO;
    @Mock private CourseDAO courseDAO;
    @Mock private EnrollmentDAO enrollmentDAO;
    @Mock private GamificationService gamificationService;
    @Mock private NotificationDispatcher dispatcher;

    private QuizService quizService;

    @BeforeEach
    void setUp() {
        quizService = new QuizService(quizDAO, courseDAO, enrollmentDAO, gamificationService, dispatcher);
    }

    @Test
    void gradesStandardAndPenaltyQuizzesAccurately() {
        Quiz quiz = buildSampleQuiz("STANDARD");
        Student student = new Student();
        student.setId(6L);
        student.setFullName("Alex");
        student.setEmail("alex@learnsphere.dev");

        when(quizDAO.findFullQuizById(1L)).thenReturn(Optional.of(quiz));
        when(enrollmentDAO.findByStudentAndCourse(6L, 10L)).thenReturn(Optional.of(new Enrollment()));
        when(quizDAO.findAttemptsByStudentAndQuiz(6L, 1L)).thenReturn(List.of());
        when(quizDAO.saveAttempt(any())).thenAnswer(inv -> inv.getArgument(0));

        // 1 right (2 pts), 1 wrong (0 pts) => 50%
        QuizAttempt stdAttempt = quizService.submitQuiz(student, 1L, Map.of(100L, 1L, 200L, 4L), Instant.now());
        assertEquals(50.0, stdAttempt.getPercentage().doubleValue());
        assertFalse(stdAttempt.isPassed());

        // Penalty mode: 1 right (+2), 1 wrong (-0.5) => 1.5 / 4 = 37.5%
        quiz.setGradingMode("PENALTY");
        QuizAttempt penAttempt = quizService.submitQuiz(student, 1L, Map.of(100L, 1L, 200L, 4L), Instant.now());
        assertEquals(37.5, penAttempt.getPercentage().doubleValue());
        verify(gamificationService, times(2)).evaluateBadges(eq(6L), anyDouble());
    }

    @Test
    void enforcesMaxAttemptsAndServerSideQuizTimer() {
        Quiz quiz = buildSampleQuiz("STANDARD");
        quiz.setMaxAttempts(1);
        quiz.setTimeLimitMinutes(10);
        Student student = new Student();
        student.setId(6L);

        when(quizDAO.findFullQuizById(1L)).thenReturn(Optional.of(quiz));
        when(enrollmentDAO.findByStudentAndCourse(6L, 10L)).thenReturn(Optional.of(new Enrollment()));

        // Missing start timestamp rejected
        assertThrows(ValidationException.class,
                () -> quizService.submitQuiz(student, 1L, Map.of(), null));

        // Expired timer (started 20 minutes ago for a 10-minute quiz) rejected
        assertThrows(ValidationException.class,
                () -> quizService.submitQuiz(student, 1L, Map.of(), Instant.now().minus(20, ChronoUnit.MINUTES)));

        when(quizDAO.findAttemptsByStudentAndQuiz(6L, 1L)).thenReturn(List.of(new QuizAttempt()));
        assertThrows(ValidationException.class,
                () -> quizService.submitQuiz(student, 1L, Map.of(), Instant.now()));
    }

    @Test
    void blocksCrossCourseQuizOrQuestionModificationByOtherInstructor() {
        Instructor intruder = new Instructor();
        intruder.setId(99L);

        Course course10 = Course.builder().id(10L).instructorId(2L).build();
        when(courseDAO.findById(10L)).thenReturn(Optional.of(course10));

        assertThrows(AuthenticationException.class,
                () -> quizService.createQuiz(intruder, 10L, "Hijack", "Desc", 10, 70, 3, "STANDARD"));

        Instructor owner = new Instructor();
        owner.setId(2L);
        Quiz quizBelongingToCourse99 = new Quiz();
        quizBelongingToCourse99.setId(5L);
        quizBelongingToCourse99.setCourseId(99L);
        when(quizDAO.findById(5L)).thenReturn(Optional.of(quizBelongingToCourse99));

        assertThrows(AuthenticationException.class,
                () -> quizService.addQuestion(owner, 10L, 5L, "Q?", 1, "", List.of(new QuestionOption(), new QuestionOption())));
    }

    private Quiz buildSampleQuiz(String mode) {
        QuestionOption q1Right = new QuestionOption();
        q1Right.setId(1L);
        q1Right.setCorrect(true);
        QuestionOption q1Wrong = new QuestionOption();
        q1Wrong.setId(2L);
        q1Wrong.setCorrect(false);
        Question q1 = new Question();
        q1.setId(100L);
        q1.setPoints(2);
        q1.setOptions(List.of(q1Right, q1Wrong));

        QuestionOption q2Right = new QuestionOption();
        q2Right.setId(3L);
        q2Right.setCorrect(true);
        QuestionOption q2Wrong = new QuestionOption();
        q2Wrong.setId(4L);
        q2Wrong.setCorrect(false);
        Question q2 = new Question();
        q2.setId(200L);
        q2.setPoints(2);
        q2.setOptions(List.of(q2Right, q2Wrong));

        Quiz quiz = new Quiz();
        quiz.setId(1L);
        quiz.setCourseId(10L);
        quiz.setTitle("Test Quiz");
        quiz.setTimeLimitMinutes(15);
        quiz.setPassingScorePercent(70);
        quiz.setMaxAttempts(3);
        quiz.setGradingMode(mode);
        quiz.setQuestions(List.of(q1, q2));
        return quiz;
    }
}
