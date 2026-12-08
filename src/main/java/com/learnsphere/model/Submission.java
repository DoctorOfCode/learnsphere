package com.learnsphere.model;

import java.time.Instant;
import java.util.List;

/**
 * Student submission for a course {@link Assignment}, implementing {@link Exportable}.
 */
public class Submission implements Exportable {

    private long id;
    private long assignmentId;
    private long studentId;
    private String submissionText;
    private String attachmentUrl;
    private Integer score;
    private String feedback;
    private SubmissionStatus status = SubmissionStatus.SUBMITTED;
    private Long gradedBy;
    private Instant submittedAt;
    private Instant gradedAt;

    // Display projections
    private String assignmentTitle;
    private int maxPoints;
    private String courseTitle;
    private long courseId;
    private String studentName;
    private String studentEmail;

    @Override
    public List<String> getCsvHeaders() {
        return List.of("Course", "Assignment", "Student", "Email", "Status", "Score", "Max Points", "Feedback", "Submitted At");
    }

    @Override
    public List<String> toCsvRow() {
        return List.of(
                courseTitle == null ? "" : courseTitle,
                assignmentTitle == null ? String.valueOf(assignmentId) : assignmentTitle,
                studentName == null ? "" : studentName,
                studentEmail == null ? "" : studentEmail,
                status.name(),
                score == null ? "" : String.valueOf(score),
                String.valueOf(maxPoints),
                feedback == null ? "" : feedback,
                submittedAt == null ? "" : submittedAt.toString()
        );
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public long getStudentId() {
        return studentId;
    }

    public void setStudentId(long studentId) {
        this.studentId = studentId;
    }

    public String getSubmissionText() {
        return submissionText;
    }

    public void setSubmissionText(String submissionText) {
        this.submissionText = submissionText;
    }

    public String getAttachmentUrl() {
        return attachmentUrl;
    }

    public void setAttachmentUrl(String attachmentUrl) {
        this.attachmentUrl = attachmentUrl;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public void setStatus(SubmissionStatus status) {
        this.status = status;
    }

    public Long getGradedBy() {
        return gradedBy;
    }

    public void setGradedBy(Long gradedBy) {
        this.gradedBy = gradedBy;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    public Instant getGradedAt() {
        return gradedAt;
    }

    public void setGradedAt(Instant gradedAt) {
        this.gradedAt = gradedAt;
    }

    public String getAssignmentTitle() {
        return assignmentTitle;
    }

    public void setAssignmentTitle(String assignmentTitle) {
        this.assignmentTitle = assignmentTitle;
    }

    public int getMaxPoints() {
        return maxPoints;
    }

    public void setMaxPoints(int maxPoints) {
        this.maxPoints = maxPoints;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public long getCourseId() {
        return courseId;
    }

    public void setCourseId(long courseId) {
        this.courseId = courseId;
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
