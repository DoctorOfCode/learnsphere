package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.QuizDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.model.Question;
import com.learnsphere.model.QuestionOption;
import com.learnsphere.model.Quiz;
import com.learnsphere.model.QuizAttempt;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * JDBC implementation of {@link QuizDAO} including transactional question creation
 * and attempt analytics persistence.
 */
public class JdbcQuizDAO implements QuizDAO {

    @Override
    public Optional<Quiz> findById(Long id) {
        String sql = "SELECT id, course_id, lesson_id, title, description, time_limit_minutes, passing_score_percent, max_attempts, grading_mode, created_at FROM quizzes WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapQuiz(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch quiz", ex);
        }
    }

    @Override
    public List<Quiz> findAll() {
        String sql = "SELECT id, course_id, lesson_id, title, description, time_limit_minutes, passing_score_percent, max_attempts, grading_mode, created_at FROM quizzes ORDER BY id DESC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Quiz> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapQuiz(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to list quizzes", ex);
        }
    }

    @Override
    public List<Quiz> findByCourseId(long courseId) {
        String sql = "SELECT id, course_id, lesson_id, title, description, time_limit_minutes, passing_score_percent, max_attempts, grading_mode, created_at FROM quizzes WHERE course_id = ? ORDER BY id ASC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Quiz> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapQuiz(rs));
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load course quizzes", ex);
        }
    }

    @Override
    public Optional<Quiz> findFullQuizById(long quizId) {
        Optional<Quiz> quizOpt = findById(quizId);
        if (quizOpt.isEmpty()) {
            return Optional.empty();
        }
        Quiz quiz = quizOpt.get();
        String qSql = "SELECT id, quiz_id, question_text, points, sort_order, explanation FROM questions WHERE quiz_id = ? ORDER BY sort_order ASC, id ASC";
        String oSql = """
                SELECT o.id, o.question_id, o.option_text, o.is_correct, o.sort_order
                FROM options o
                JOIN questions q ON o.question_id = q.id
                WHERE q.quiz_id = ?
                ORDER BY q.sort_order ASC, o.sort_order ASC, o.id ASC
                """;
        try (Connection conn = DataSourceProvider.getConnection()) {
            Map<Long, Question> questionMap = new LinkedHashMap<>();
            try (PreparedStatement qPs = conn.prepareStatement(qSql)) {
                qPs.setLong(1, quizId);
                try (ResultSet rs = qPs.executeQuery()) {
                    while (rs.next()) {
                        Question q = new Question();
                        q.setId(rs.getLong("id"));
                        q.setQuizId(rs.getLong("quiz_id"));
                        q.setQuestionText(rs.getString("question_text"));
                        q.setPoints(rs.getInt("points"));
                        q.setSortOrder(rs.getInt("sort_order"));
                        q.setExplanation(rs.getString("explanation"));
                        questionMap.put(q.getId(), q);
                    }
                }
            }

            try (PreparedStatement oPs = conn.prepareStatement(oSql)) {
                oPs.setLong(1, quizId);
                try (ResultSet rs = oPs.executeQuery()) {
                    while (rs.next()) {
                        QuestionOption opt = new QuestionOption();
                        opt.setId(rs.getLong("id"));
                        opt.setQuestionId(rs.getLong("question_id"));
                        opt.setOptionText(rs.getString("option_text"));
                        opt.setCorrect(rs.getBoolean("is_correct"));
                        opt.setSortOrder(rs.getInt("sort_order"));
                        Question parent = questionMap.get(opt.getQuestionId());
                        if (parent != null) {
                            parent.getOptions().add(opt);
                        }
                    }
                }
            }
            quiz.setQuestions(new ArrayList<>(questionMap.values()));
            return Optional.of(quiz);
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load full quiz questions", ex);
        }
    }

    @Override
    public Quiz save(Quiz entity) {
        String sql = """
                INSERT INTO quizzes (course_id, lesson_id, title, description, time_limit_minutes,
                                     passing_score_percent, max_attempts, grading_mode)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, entity.getCourseId());
            if (entity.getLessonId() == null) {
                ps.setNull(2, Types.BIGINT);
            } else {
                ps.setLong(2, entity.getLessonId());
            }
            ps.setString(3, entity.getTitle());
            ps.setString(4, entity.getDescription());
            ps.setInt(5, entity.getTimeLimitMinutes());
            ps.setInt(6, entity.getPassingScorePercent());
            ps.setInt(7, entity.getMaxAttempts());
            ps.setString(8, entity.getGradingMode());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getLong(1));
                }
            }
            return entity;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to create quiz", ex);
        }
    }

    @Override
    public void update(Quiz entity) {
        String sql = """
                UPDATE quizzes
                SET title = ?, description = ?, time_limit_minutes = ?, passing_score_percent = ?,
                    max_attempts = ?, grading_mode = ?
                WHERE id = ?
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getTitle());
            ps.setString(2, entity.getDescription());
            ps.setInt(3, entity.getTimeLimitMinutes());
            ps.setInt(4, entity.getPassingScorePercent());
            ps.setInt(5, entity.getMaxAttempts());
            ps.setString(6, entity.getGradingMode());
            ps.setLong(7, entity.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update quiz", ex);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM quizzes WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete quiz", ex);
        }
    }

    @Override
    public Question saveQuestionWithOptions(Question question, List<QuestionOption> options) {
        String qSql = "INSERT INTO questions (quiz_id, question_text, points, sort_order, explanation) VALUES (?, ?, ?, ?, ?)";
        String oSql = "INSERT INTO options (question_id, option_text, is_correct, sort_order) VALUES (?, ?, ?, ?)";
        try (Connection conn = DataSourceProvider.getConnection()) {
            boolean prev = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement qPs = conn.prepareStatement(qSql, Statement.RETURN_GENERATED_KEYS)) {
                    qPs.setLong(1, question.getQuizId());
                    qPs.setString(2, question.getQuestionText());
                    qPs.setInt(3, question.getPoints());
                    qPs.setInt(4, question.getSortOrder());
                    qPs.setString(5, question.getExplanation());
                    qPs.executeUpdate();
                    try (ResultSet keys = qPs.getGeneratedKeys()) {
                        if (keys.next()) {
                            question.setId(keys.getLong(1));
                        }
                    }
                }
                if (options != null && !options.isEmpty()) {
                    try (PreparedStatement oPs = conn.prepareStatement(oSql)) {
                        for (QuestionOption opt : options) {
                            opt.setQuestionId(question.getId());
                            oPs.setLong(1, question.getId());
                            oPs.setString(2, opt.getOptionText());
                            oPs.setBoolean(3, opt.isCorrect());
                            oPs.setInt(4, opt.getSortOrder());
                            oPs.addBatch();
                        }
                        oPs.executeBatch();
                    }
                }
                question.setOptions(options);
                conn.commit();
                return question;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(prev);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to save quiz question", ex);
        }
    }

    @Override
    public QuizAttempt saveAttempt(QuizAttempt attempt) {
        String sql = """
                INSERT INTO quiz_attempts (quiz_id, student_id, score_points, total_points, percentage,
                                           passed, answers_json, started_at, submitted_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, attempt.getQuizId());
            ps.setLong(2, attempt.getStudentId());
            ps.setBigDecimal(3, attempt.getScorePoints());
            ps.setBigDecimal(4, attempt.getTotalPoints());
            ps.setBigDecimal(5, attempt.getPercentage());
            ps.setBoolean(6, attempt.isPassed());
            ps.setString(7, attempt.getAnswersJson());
            ps.setTimestamp(8, Timestamp.from(attempt.getStartedAt()));
            ps.setTimestamp(9, Timestamp.from(attempt.getSubmittedAt()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    attempt.setId(keys.getLong(1));
                }
            }
            return attempt;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to record quiz attempt", ex);
        }
    }

    @Override
    public List<QuizAttempt> findAttemptsByStudentAndQuiz(long studentId, long quizId) {
        String sql = """
                SELECT qa.id, qa.quiz_id, qa.student_id, qa.score_points, qa.total_points,
                       qa.percentage, qa.passed, qa.answers_json, qa.started_at, qa.submitted_at,
                       q.title AS quiz_title, u.full_name AS student_name, u.email AS student_email
                FROM quiz_attempts qa
                JOIN quizzes q ON qa.quiz_id = q.id
                JOIN users u ON qa.student_id = u.id
                WHERE qa.student_id = ? AND qa.quiz_id = ?
                ORDER BY qa.submitted_at DESC
                """;
        return queryAttempts(sql, studentId, quizId);
    }

    @Override
    public List<QuizAttempt> findAttemptsByStudent(long studentId) {
        String sql = """
                SELECT qa.id, qa.quiz_id, qa.student_id, qa.score_points, qa.total_points,
                       qa.percentage, qa.passed, qa.answers_json, qa.started_at, qa.submitted_at,
                       q.title AS quiz_title, u.full_name AS student_name, u.email AS student_email
                FROM quiz_attempts qa
                JOIN quizzes q ON qa.quiz_id = q.id
                JOIN users u ON qa.student_id = u.id
                WHERE qa.student_id = ?
                ORDER BY qa.submitted_at DESC
                """;
        return queryAttempts(sql, studentId, null);
    }

    @Override
    public List<QuizAttempt> findAttemptsByCourse(long courseId) {
        String sql = """
                SELECT qa.id, qa.quiz_id, qa.student_id, qa.score_points, qa.total_points,
                       qa.percentage, qa.passed, qa.answers_json, qa.started_at, qa.submitted_at,
                       q.title AS quiz_title, u.full_name AS student_name, u.email AS student_email
                FROM quiz_attempts qa
                JOIN quizzes q ON qa.quiz_id = q.id
                JOIN users u ON qa.student_id = u.id
                WHERE q.course_id = ?
                ORDER BY qa.submitted_at DESC
                """;
        return queryAttempts(sql, courseId, null);
    }

    private List<QuizAttempt> queryAttempts(String sql, long param1, Long param2) {
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, param1);
            if (param2 != null) {
                ps.setLong(2, param2);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<QuizAttempt> list = new ArrayList<>();
                while (rs.next()) {
                    QuizAttempt qa = new QuizAttempt();
                    qa.setId(rs.getLong("id"));
                    qa.setQuizId(rs.getLong("quiz_id"));
                    qa.setStudentId(rs.getLong("student_id"));
                    qa.setScorePoints(rs.getBigDecimal("score_points"));
                    qa.setTotalPoints(rs.getBigDecimal("total_points"));
                    qa.setPercentage(rs.getBigDecimal("percentage"));
                    qa.setPassed(rs.getBoolean("passed"));
                    qa.setAnswersJson(rs.getString("answers_json"));
                    Timestamp start = rs.getTimestamp("started_at");
                    qa.setStartedAt(start == null ? null : start.toInstant());
                    Timestamp sub = rs.getTimestamp("submitted_at");
                    qa.setSubmittedAt(sub == null ? null : sub.toInstant());
                    qa.setQuizTitle(rs.getString("quiz_title"));
                    qa.setStudentName(rs.getString("student_name"));
                    qa.setStudentEmail(rs.getString("student_email"));
                    list.add(qa);
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch quiz attempts", ex);
        }
    }

    private Quiz mapQuiz(ResultSet rs) throws SQLException {
        Quiz q = new Quiz();
        q.setId(rs.getLong("id"));
        q.setCourseId(rs.getLong("course_id"));
        long lid = rs.getLong("lesson_id");
        q.setLessonId(rs.wasNull() ? null : lid);
        q.setTitle(rs.getString("title"));
        q.setDescription(rs.getString("description"));
        q.setTimeLimitMinutes(rs.getInt("time_limit_minutes"));
        q.setPassingScorePercent(rs.getInt("passing_score_percent"));
        q.setMaxAttempts(rs.getInt("max_attempts"));
        q.setGradingMode(rs.getString("grading_mode"));
        Timestamp created = rs.getTimestamp("created_at");
        q.setCreatedAt(created == null ? null : created.toInstant());
        return q;
    }
}
