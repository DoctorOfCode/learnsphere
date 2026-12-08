package com.learnsphere.dao;

import com.learnsphere.model.Question;
import com.learnsphere.model.QuestionOption;
import com.learnsphere.model.Quiz;
import com.learnsphere.model.QuizAttempt;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for {@link Quiz}, {@link Question}, {@link QuestionOption}, and {@link QuizAttempt}.
 */
public interface QuizDAO extends Repository<Quiz, Long> {

    List<Quiz> findByCourseId(long courseId);

    Optional<Quiz> findFullQuizById(long quizId);

    Question saveQuestionWithOptions(Question question, List<QuestionOption> options);

    QuizAttempt saveAttempt(QuizAttempt attempt);

    List<QuizAttempt> findAttemptsByStudentAndQuiz(long studentId, long quizId);

    List<QuizAttempt> findAttemptsByStudent(long studentId);

    List<QuizAttempt> findAttemptsByCourse(long courseId);
}
