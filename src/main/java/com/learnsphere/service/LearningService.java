package com.learnsphere.service;

import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.dao.LessonDAO;
import com.learnsphere.dao.LessonProgressDAO;
import com.learnsphere.dao.StudyLogDAO;
import com.learnsphere.exception.EnrollmentException;
import com.learnsphere.exception.ResourceNotFoundException;
import com.learnsphere.model.Course;
import com.learnsphere.model.Enrollment;
import com.learnsphere.model.Lesson;
import com.learnsphere.model.LessonProgress;
import com.learnsphere.model.Section;
import com.learnsphere.model.User;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Drives the course learning player, progress percentage recalculation,
 * video resume positions, daily study logs, and automatic certificate issuance.
 */
public class LearningService {

    private final CourseService courseService;
    private final EnrollmentDAO enrollmentDAO;
    private final LessonDAO lessonDAO;
    private final LessonProgressDAO lessonProgressDAO;
    private final StudyLogDAO studyLogDAO;
    private final CertificateService certificateService;
    private final GamificationService gamificationService;

    public LearningService(CourseService courseService, EnrollmentDAO enrollmentDAO, LessonDAO lessonDAO,
                           LessonProgressDAO lessonProgressDAO, StudyLogDAO studyLogDAO,
                           CertificateService certificateService, GamificationService gamificationService) {
        this.courseService = courseService;
        this.enrollmentDAO = enrollmentDAO;
        this.lessonDAO = lessonDAO;
        this.lessonProgressDAO = lessonProgressDAO;
        this.studyLogDAO = studyLogDAO;
        this.certificateService = certificateService;
        this.gamificationService = gamificationService;
    }

    public PlayerContext loadPlayerContext(User student, long courseId, Long requestedLessonId) {
        Enrollment enrollment = enrollmentDAO.findByStudentAndCourse(student.getId(), courseId)
                .orElseThrow(() -> new EnrollmentException("Please enroll in this course to access the learning player.", 403));

        Course course = courseService.getCourseWithCurriculum(courseId);
        List<LessonProgress> progressList = lessonProgressDAO.findByEnrollment(enrollment.getId());
        Set<Long> completedIds = progressList.stream()
                .filter(LessonProgress::isCompleted)
                .map(LessonProgress::getLessonId)
                .collect(Collectors.toSet());

        Lesson activeLesson = null;
        Lesson firstLesson = null;
        Lesson lastLesson = null;
        Lesson nextLesson = null;
        Lesson prevLesson = null;

        List<Lesson> orderedLessons = course.getSections().stream()
                .flatMap(s -> s.getLessons().stream())
                .toList();

        for (Section s : course.getSections()) {
            for (Lesson l : s.getLessons()) {
                l.setCompleted(completedIds.contains(l.getId()));
                if (firstLesson == null) {
                    firstLesson = l;
                }
                if (requestedLessonId != null && l.getId() == requestedLessonId) {
                    activeLesson = l;
                } else if (requestedLessonId == null && enrollment.getLastLessonId() != null
                        && l.getId() == enrollment.getLastLessonId()) {
                    lastLesson = l;
                }
            }
        }

        if (activeLesson == null) {
            activeLesson = (lastLesson != null) ? lastLesson : firstLesson;
        }
        if (activeLesson != null) {
            enrollmentDAO.updateLastLesson(enrollment.getId(), activeLesson.getId());
            for (int i = 0; i < orderedLessons.size(); i++) {
                if (orderedLessons.get(i).getId() == activeLesson.getId()) {
                    if (i > 0) {
                        prevLesson = orderedLessons.get(i - 1);
                    }
                    if (i + 1 < orderedLessons.size()) {
                        nextLesson = orderedLessons.get(i + 1);
                    }
                    break;
                }
            }
        }

        return new PlayerContext(course, enrollment, activeLesson, prevLesson, nextLesson, completedIds.size(), orderedLessons.size());
    }

    /**
     * Records lesson completion/position, logs daily study time, updates streak,
     * and issues a completion certificate automatically upon 100% progress.
     */
    public ProgressUpdateResult updateLessonProgress(User student, long courseId, long lessonId,
                                                     boolean completed, int positionSeconds, int studySeconds) {
        Enrollment enrollment = enrollmentDAO.findByStudentAndCourse(student.getId(), courseId)
                .orElseThrow(() -> new EnrollmentException("Enrollment required.", 403));

        Lesson lesson = lessonDAO.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found."));

        Course course = courseService.getCourseWithCurriculum(courseId);
        boolean belongsToCourse = course.getSections().stream()
                .flatMap(s -> s.getLessons().stream())
                .anyMatch(l -> l.getId() == lesson.getId());
        if (!belongsToCourse) {
            throw new EnrollmentException("Lesson does not belong to this course.", 403);
        }

        lessonProgressDAO.upsertProgress(enrollment.getId(), lesson.getId(), completed, positionSeconds, studySeconds);

        int totalLessons = Math.max(1, lessonDAO.countByCourseId(courseId));
        int completedCount = lessonProgressDAO.countCompletedLessons(enrollment.getId());
        double pct = Math.min(100.0, (completedCount * 100.0) / totalLessons);
        BigDecimal pctBd = BigDecimal.valueOf(pct).setScale(2, RoundingMode.HALF_UP);
        boolean courseCompleted = completedCount >= totalLessons;

        enrollmentDAO.updateProgress(enrollment.getId(), pctBd, lessonId, courseCompleted);

        int minutesLogged = Math.max(completed ? 5 : 0, studySeconds / 60);
        if (minutesLogged > 0) {
            studyLogDAO.addStudyMinutes(student.getId(), courseId, LocalDate.now(), minutesLogged);
        }
        gamificationService.recordStudyActivity(student);

        boolean certificateIssued = false;
        if (courseCompleted) {
            certificateService.issueIfCompleted(student.getId(), courseId);
            gamificationService.evaluateBadges(student.getId(), null);
            certificateIssued = true;
        }

        return new ProgressUpdateResult(pctBd, completedCount, totalLessons, courseCompleted, certificateIssued);
    }

    public Map<LocalDate, Integer> getStudyTimeline(long userId, int days) {
        return studyLogDAO.findDailyMinutes(userId, days);
    }

    /**
     * Learning player state exposing standard JavaBean getters for Jakarta EL 5.0 compatibility.
     */
    public record PlayerContext(Course course, Enrollment enrollment, Lesson activeLesson,
                                Lesson previousLesson, Lesson nextLesson,
                                int completedCount, int totalCount) {

        public Course getCourse() {
            return course;
        }

        public Enrollment getEnrollment() {
            return enrollment;
        }

        public Lesson getActiveLesson() {
            return activeLesson;
        }

        public Lesson getPreviousLesson() {
            return previousLesson;
        }

        public Lesson getNextLesson() {
            return nextLesson;
        }

        public int getCompletedCount() {
            return completedCount;
        }

        public int getTotalCount() {
            return totalCount;
        }
    }

    /**
     * Progress update DTO exposing standard JavaBean getters alongside record accessors.
     */
    public record ProgressUpdateResult(BigDecimal progressPercent, int completedLessons,
                                       int totalLessons, boolean courseCompleted, boolean certificateIssued) {

        public BigDecimal getProgressPercent() {
            return progressPercent;
        }

        public int getCompletedLessons() {
            return completedLessons;
        }

        public int getTotalLessons() {
            return totalLessons;
        }

        public boolean isCourseCompleted() {
            return courseCompleted;
        }

        public boolean isCertificateIssued() {
            return certificateIssued;
        }
    }
}
