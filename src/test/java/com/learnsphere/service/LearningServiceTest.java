package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.dao.LessonDAO;
import com.learnsphere.dao.LessonProgressDAO;
import com.learnsphere.dao.StudyLogDAO;
import com.learnsphere.exception.EnrollmentException;
import com.learnsphere.model.Certificate;
import com.learnsphere.model.Course;
import com.learnsphere.model.Enrollment;
import com.learnsphere.model.Lesson;
import com.learnsphere.model.LessonProgress;
import com.learnsphere.model.Section;
import com.learnsphere.model.Student;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LearningServiceTest {

    @Mock private CourseService courseService;
    @Mock private EnrollmentDAO enrollmentDAO;
    @Mock private LessonDAO lessonDAO;
    @Mock private LessonProgressDAO progressDAO;
    @Mock private StudyLogDAO studyLogDAO;
    @Mock private CertificateService certificateService;
    @Mock private GamificationService gamificationService;

    private LearningService learningService;

    @BeforeEach
    void setUp() {
        learningService = new LearningService(courseService, enrollmentDAO, lessonDAO, progressDAO,
                studyLogDAO, certificateService, gamificationService);
    }

    @Test
    void issuesCertificateAutomaticallyWhenLastLessonCompleted() {
        Student student = new Student();
        student.setId(6L);

        Enrollment enrollment = new Enrollment();
        enrollment.setId(11L);
        enrollment.setStudentId(6L);
        enrollment.setCourseId(1L);

        Lesson lesson = new Lesson();
        lesson.setId(4L);

        Section sec = new Section();
        sec.setId(1L);
        sec.setLessons(List.of(lesson));
        Course course = Course.builder().id(1L).title("Java").build();
        course.setSections(List.of(sec));

        when(enrollmentDAO.findByStudentAndCourse(6L, 1L)).thenReturn(Optional.of(enrollment));
        when(lessonDAO.findById(4L)).thenReturn(Optional.of(lesson));
        when(courseService.getCourseWithCurriculum(1L)).thenReturn(course);
        when(lessonDAO.countByCourseId(1L)).thenReturn(4);
        when(progressDAO.countCompletedLessons(11L)).thenReturn(4);
        when(certificateService.issueIfCompleted(6L, 1L)).thenReturn(new Certificate());

        LearningService.ProgressUpdateResult res =
                learningService.updateLessonProgress(student, 1L, 4L, true, 900, 600);

        assertEquals(0, res.progressPercent().compareTo(new BigDecimal("100.00")));
        assertTrue(res.courseCompleted());
        assertTrue(res.certificateIssued());
        verify(studyLogDAO).addStudyMinutes(eq(6L), eq(1L), any(LocalDate.class), eq(10));
        verify(certificateService).issueIfCompleted(6L, 1L);
    }

    @Test
    void rejectsCrossCourseLessonProgressForgery() {
        Student student = new Student();
        student.setId(6L);
        Enrollment enrollment = new Enrollment();
        enrollment.setId(11L);
        enrollment.setCourseId(1L);

        Lesson foreignLesson = new Lesson();
        foreignLesson.setId(99L);

        Lesson ownedLesson = new Lesson();
        ownedLesson.setId(1L);
        Section sec = new Section();
        sec.setLessons(List.of(ownedLesson));
        Course course = Course.builder().id(1L).build();
        course.setSections(List.of(sec));

        when(enrollmentDAO.findByStudentAndCourse(6L, 1L)).thenReturn(Optional.of(enrollment));
        when(lessonDAO.findById(99L)).thenReturn(Optional.of(foreignLesson));
        when(courseService.getCourseWithCurriculum(1L)).thenReturn(course);

        assertThrows(EnrollmentException.class,
                () -> learningService.updateLessonProgress(student, 1L, 99L, true, 0, 60));
        verify(progressDAO, never()).upsertProgress(anyLong(), anyLong(), anyBoolean(), anyInt(), anyInt());
    }

    @Test
    void loadsPlayerContextWithPrevNextNavigationAndCompletionState() {
        Student student = new Student();
        student.setId(6L);

        Enrollment enrollment = new Enrollment();
        enrollment.setId(11L);
        enrollment.setStudentId(6L);
        enrollment.setCourseId(1L);
        enrollment.setLastLessonId(2L);

        Lesson l1 = new Lesson();
        l1.setId(1L);
        Lesson l2 = new Lesson();
        l2.setId(2L);
        Lesson l3 = new Lesson();
        l3.setId(3L);

        Section sec = new Section();
        sec.setId(1L);
        sec.setLessons(List.of(l1, l2, l3));

        Course course = Course.builder().id(1L).title("Java").build();
        course.setSections(List.of(sec));

        LessonProgress lp = new LessonProgress();
        lp.setLessonId(1L);
        lp.setCompleted(true);

        when(enrollmentDAO.findByStudentAndCourse(6L, 1L)).thenReturn(Optional.of(enrollment));
        when(courseService.getCourseWithCurriculum(1L)).thenReturn(course);
        when(progressDAO.findByEnrollment(11L)).thenReturn(List.of(lp));

        LearningService.PlayerContext ctx = learningService.loadPlayerContext(student, 1L, null);
        assertEquals(2L, ctx.activeLesson().getId());
        assertEquals(1L, ctx.previousLesson().getId());
        assertEquals(3L, ctx.nextLesson().getId());
        assertEquals(1, ctx.completedCount());
        assertEquals(3, ctx.totalCount());
        verify(enrollmentDAO).updateLastLesson(11L, 2L);
    }
}
