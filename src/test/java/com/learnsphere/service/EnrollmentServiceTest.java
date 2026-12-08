package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.exception.EnrollmentException;
import com.learnsphere.model.Course;
import com.learnsphere.model.CourseStatus;
import com.learnsphere.model.Enrollment;
import com.learnsphere.model.Notification;
import com.learnsphere.model.Student;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock private EnrollmentDAO enrollmentDAO;
    @Mock private CourseDAO courseDAO;
    @Mock private CacheManager cacheManager;
    @Mock private NotificationDispatcher dispatcher;

    private EnrollmentSeatManager seatManager;
    private EnrollmentService enrollmentService;

    @BeforeEach
    void setUp() {
        seatManager = new EnrollmentSeatManager();
        enrollmentService = new EnrollmentService(enrollmentDAO, courseDAO, seatManager, cacheManager, dispatcher);
    }

    @Test
    void enrollsStudentAndReleasesSeatOnRollback() {
        Student student = new Student();
        student.setId(5L);
        student.setFullName("Alex");

        Course course = Course.builder().id(10L).instructorId(2L).title("Java").slug("java")
                .status(CourseStatus.PUBLISHED).maxSeats(1).build();

        when(courseDAO.findById(10L)).thenReturn(Optional.of(course));
        when(enrollmentDAO.findByStudentAndCourse(5L, 10L)).thenReturn(Optional.empty());
        when(enrollmentDAO.enrollWithNotificationTransaction(eq(5L), eq(10L), eq(1), any(Notification.class)))
                .thenThrow(new RuntimeException("DB error"))
                .thenReturn(new Enrollment());

        assertThrows(RuntimeException.class, () -> enrollmentService.enroll(student, 10L));
        assertEquals(1, seatManager.getRemainingSeats(10L, 1)); // Seat released after failure

        Enrollment ok = enrollmentService.enroll(student, 10L);
        assertNotNull(ok);
        assertEquals(0, seatManager.getRemainingSeats(10L, 1));
        verify(dispatcher).publish(any(Notification.class));
    }

    @Test
    void rejectsDraftOrDuplicateEnrollment() {
        Student student = new Student();
        student.setId(5L);

        Course draft = Course.builder().id(1L).status(CourseStatus.DRAFT).maxSeats(10).build();
        when(courseDAO.findById(1L)).thenReturn(Optional.of(draft));
        assertThrows(EnrollmentException.class, () -> enrollmentService.enroll(student, 1L));

        Course pub = Course.builder().id(2L).status(CourseStatus.PUBLISHED).maxSeats(10).build();
        when(courseDAO.findById(2L)).thenReturn(Optional.of(pub));
        when(enrollmentDAO.findByStudentAndCourse(5L, 2L)).thenReturn(Optional.of(new Enrollment()));
        assertThrows(EnrollmentException.class, () -> enrollmentService.enroll(student, 2L));
    }

    @Test
    void preventsRaceConditionUnderConcurrentSeatReservations() throws InterruptedException {
        int maxSeats = 5;
        int threads = 25;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);
        AtomicInteger successes = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    if (seatManager.tryReserveSeat(99L, maxSeats)) {
                        successes.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        latch.await();
        pool.shutdownNow();

        assertEquals(maxSeats, successes.get());
        assertEquals(0, seatManager.getRemainingSeats(99L, maxSeats));
    }
}
