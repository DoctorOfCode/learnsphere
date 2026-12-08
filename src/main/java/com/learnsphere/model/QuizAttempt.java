package com.learnsphere.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Recorded student attempt for a {@link Quiz}, implementing {@link Exportable}
 * for CSV gradebook exports.
 */
public class QuizAttempt implements Exportable {

    private long id;
    private long quizId;
    private long studentId;
    private BigDecimal scorePoints;
    private BigDecimal totalPoints;
    private BigDecimal percentage;
    private boolean passed;
    private String answersJson;
    private Instant startedAt;
    private Instant submittedAt;

    // Display projections
    private String quizTitle;
    private String studentName;
    private String studentEmail;

    @Override
    public List<String> getCsvHeaders() {
        return List.of("Student Name", "Student Email", "Quiz", "Score", "Total", "Percentage", "Passed", "Submitted At");
    }

    @Override
    public List<String> toCsvRow() {
        return List.of(
                studentName == null ? "" : studentName,
                studentEmail == null ? "" : studentEmail,
                quizTitle == null ? String.valueOf(quizId) : quizTitle,
                scorePoints == null ? "0" : scorePoints.toPlainString(),
                totalPoints == null ? "0" : totalPoints.toPlainString(),
                percentage == null ? "0" : percentage.toPlainString() + "%",
                passed ? "PASS" : "RETRY",
                submittedAt == null ? "" : submittedAt.toString()
        );
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getQuizId() {
        return quizId;
    }

    public void setQuizId(long quizId) {
        this.quizId = quizId;
    }

    public long getStudentId() {
        return studentId;
    }

    public void setStudentId(long studentId) {
        this.studentId = studentId;
    }

    public BigDecimal getScorePoints() {
        return scorePoints;
    }

    public void setScorePoints(BigDecimal scorePoints) {
        this.scorePoints = scorePoints;
    }

    public BigDecimal getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(BigDecimal totalPoints) {
        this.totalPoints = totalPoints;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public String getAnswersJson() {
        return answersJson;
    }

    public void setAnswersJson(String answersJson) {
        this.answersJson = answersJson;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getQuizTitle() {
        return quizTitle;
    }

    public void setQuizTitle(String quizTitle) {
        this.quizTitle = quizTitle;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }
}
