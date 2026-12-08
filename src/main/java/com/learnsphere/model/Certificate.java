package com.learnsphere.model;

import java.time.Instant;

/**
 * Verifiable course completion credential generated upon 100% lesson progress.
 */
public class Certificate {

    private long id;
    private long studentId;
    private long courseId;
    private String certificateCode;
    private Instant issuedAt;

    // Display fields
    private String studentName;
    private String courseTitle;
    private String instructorName;
    private int courseDurationMinutes;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getStudentId() {
        return studentId;
    }

    public void setStudentId(long studentId) {
        this.studentId = studentId;
    }

    public long getCourseId() {
        return courseId;
    }

    public void setCourseId(long courseId) {
        this.courseId = courseId;
    }

    public String getCertificateCode() {
        return certificateCode;
    }

    public void setCertificateCode(String certificateCode) {
        this.certificateCode = certificateCode;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(Instant issuedAt) {
        this.issuedAt = issuedAt;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public void setInstructorName(String instructorName) {
        this.instructorName = instructorName;
    }

    public int getCourseDurationMinutes() {
        return courseDurationMinutes;
    }

    public void setCourseDurationMinutes(int courseDurationMinutes) {
        this.courseDurationMinutes = courseDurationMinutes;
    }
}
