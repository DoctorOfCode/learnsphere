package com.learnsphere.dao;

import static org.junit.jupiter.api.Assertions.*;

import com.learnsphere.dao.impl.JdbcAssignmentDAO;
import com.learnsphere.dao.impl.JdbcCourseDAO;
import com.learnsphere.dao.impl.JdbcQuizDAO;
import com.learnsphere.model.Assignment;
import com.learnsphere.model.Course;
import com.learnsphere.model.CourseLevel;
import com.learnsphere.model.CourseStatus;
import com.learnsphere.model.Question;
import com.learnsphere.model.QuestionOption;
import com.learnsphere.model.Quiz;
import com.learnsphere.model.Submission;
import com.learnsphere.model.SubmissionStatus;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcAssessmentDAOTest {

    private CourseDAO courseDAO;
    private QuizDAO quizDAO;
    private AssignmentDAO assignmentDAO;

    @BeforeEach
    void setUp() throws Exception {
        H2DatabaseSupport.initSchemaAndSeed();
        try (Connection conn = com.learnsphere.config.DataSourceProvider.getConnection();
             Statement st = conn.createStatement()) {
            st.execute("""
                    CREATE TABLE quizzes (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        course_id BIGINT NOT NULL,
                        lesson_id BIGINT,
                        title VARCHAR(180) NOT NULL,
                        description TEXT,
                        time_limit_minutes INT DEFAULT 15,
                        passing_score_percent INT DEFAULT 70,
                        max_attempts INT DEFAULT 3,
                        grading_mode VARCHAR(20) DEFAULT 'STANDARD',
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )""");
            st.execute("""
                    CREATE TABLE questions (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        quiz_id BIGINT NOT NULL,
                        question_text TEXT NOT NULL,
                        points INT DEFAULT 1,
                        sort_order INT DEFAULT 1,
                        explanation TEXT
                    )""");
            st.execute("""
                    CREATE TABLE options (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        question_id BIGINT NOT NULL,
                        option_text VARCHAR(500) NOT NULL,
                        is_correct TINYINT(1) DEFAULT 0,
                        sort_order INT DEFAULT 1
                    )""");
            st.execute("""
                    CREATE TABLE assignments (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        course_id BIGINT NOT NULL,
                        title VARCHAR(180) NOT NULL,
                        instructions TEXT NOT NULL,
                        max_points INT DEFAULT 100,
                        due_at TIMESTAMP,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )""");
            st.execute("""
                    CREATE TABLE submissions (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        assignment_id BIGINT NOT NULL,
                        student_id BIGINT NOT NULL,
                        submission_text TEXT NOT NULL,
                        attachment_url VARCHAR(500),
                        score INT,
                        feedback TEXT,
                        status VARCHAR(20) DEFAULT 'SUBMITTED',
                        graded_by BIGINT,
                        submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        graded_at TIMESTAMP,
                        UNIQUE (assignment_id, student_id)
                    )""");
        }
        courseDAO = new JdbcCourseDAO();
        quizDAO = new JdbcQuizDAO();
        assignmentDAO = new JdbcAssignmentDAO();
    }

    @Test
    void persistsQuizQuestionsOptionsAndGradesAssignmentSubmission() {
        Course course = courseDAO.save(Course.builder()
                .instructorId(1L)
                .categoryId(1L)
                .title("JDBC Deep Dive")
                .slug("jdbc-deep-dive")
                .subtitle("Transactions and Pools")
                .description("Full details")
                .level(CourseLevel.INTERMEDIATE)
                .status(CourseStatus.PUBLISHED)
                .build());

        Quiz quiz = new Quiz();
        quiz.setCourseId(course.getId());
        quiz.setTitle("JDBC Quiz");
        quiz.setTimeLimitMinutes(10);
        quiz.setPassingScorePercent(70);
        quiz.setMaxAttempts(2);
        quiz.setGradingMode("STANDARD");
        Quiz savedQuiz = quizDAO.save(quiz);

        Question q = new Question();
        q.setQuizId(savedQuiz.getId());
        q.setQuestionText("Which class prevents SQL injection?");
        q.setPoints(2);
        q.setSortOrder(1);
        QuestionOption o1 = new QuestionOption();
        o1.setOptionText("PreparedStatement");
        o1.setCorrect(true);
        o1.setSortOrder(1);
        QuestionOption o2 = new QuestionOption();
        o2.setOptionText("Statement");
        o2.setCorrect(false);
        o2.setSortOrder(2);
        quizDAO.saveQuestionWithOptions(q, List.of(o1, o2));

        Quiz loaded = quizDAO.findFullQuizById(savedQuiz.getId()).orElseThrow();
        assertEquals(1, loaded.getQuestions().size());
        assertEquals(2, loaded.getQuestions().get(0).getOptions().size());

        Assignment a = new Assignment();
        a.setCourseId(course.getId());
        a.setTitle("Pool Lab");
        a.setInstructions("Configure HikariCP");
        a.setMaxPoints(100);
        Assignment savedAssignment = assignmentDAO.save(a);

        Submission sub = new Submission();
        sub.setAssignmentId(savedAssignment.getId());
        sub.setStudentId(2L);
        sub.setSubmissionText("Done");
        assignmentDAO.saveOrUpdateSubmission(sub);

        Submission fetched = assignmentDAO.findSubmission(savedAssignment.getId(), 2L).orElseThrow();
        assignmentDAO.gradeSubmission(fetched.getId(), 94, "Well done", 1L);

        Submission graded = assignmentDAO.findSubmissionById(fetched.getId()).orElseThrow();
        assertEquals(SubmissionStatus.GRADED, graded.getStatus());
        assertEquals(94, graded.getScore());
    }
}
