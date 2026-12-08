package com.learnsphere.dao;

import com.learnsphere.model.Assignment;
import com.learnsphere.model.Submission;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for {@link Assignment} and student {@link Submission} records.
 */
public interface AssignmentDAO extends Repository<Assignment, Long> {

    List<Assignment> findByCourseId(long courseId);

    Optional<Submission> findSubmission(long assignmentId, long studentId);

    Optional<Submission> findSubmissionById(long submissionId);

    List<Submission> findSubmissionsByCourse(long courseId);

    List<Submission> findSubmissionsByInstructor(long instructorId);

    List<Submission> findSubmissionsByStudent(long studentId);

    Submission saveOrUpdateSubmission(Submission submission);

    void gradeSubmission(long submissionId, int score, String feedback, long graderId);
}
