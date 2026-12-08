package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.learnsphere.dao.CertificateDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.exception.ValidationException;
import com.learnsphere.model.Certificate;
import com.learnsphere.model.Enrollment;
import com.learnsphere.model.EnrollmentStatus;
import com.learnsphere.model.Notification;
import com.learnsphere.model.Student;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CertificateServiceTest {

    @Mock private CertificateDAO certificateDAO;
    @Mock private EnrollmentDAO enrollmentDAO;
    @Mock private NotificationDispatcher dispatcher;

    private CertificateService certificateService;

    @BeforeEach
    void setUp() {
        certificateService = new CertificateService(certificateDAO, enrollmentDAO, dispatcher);
    }

    @Test
    void issuesCertificateAndGeneratesValidOpenPdfBytes() {
        Enrollment completed = new Enrollment();
        completed.setStudentId(6L);
        completed.setCourseId(1L);
        completed.setStatus(EnrollmentStatus.COMPLETED);
        completed.setProgressPercent(new BigDecimal("100.00"));
        completed.setCourseTitle("Java 17 Systems");

        Certificate stored = new Certificate();
        stored.setStudentId(6L);
        stored.setCourseId(1L);
        stored.setStudentName("Alex Rivera");
        stored.setCourseTitle("Java 17 Systems");
        stored.setInstructorName("Marcus Chen");
        stored.setCertificateCode("LS-2026-TEST0001");
        stored.setIssuedAt(Instant.now());

        when(certificateDAO.findByStudentAndCourse(6L, 1L)).thenReturn(Optional.empty());
        when(enrollmentDAO.findByStudentAndCourse(6L, 1L)).thenReturn(Optional.of(completed));
        when(certificateDAO.save(any(Certificate.class))).thenAnswer(inv -> {
            Certificate c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });
        when(certificateDAO.findByCode(anyString())).thenReturn(Optional.of(stored));

        Certificate cert = certificateService.issueIfCompleted(6L, 1L);
        assertNotNull(cert.getCertificateCode());
        verify(dispatcher).publish(any(Notification.class));

        Student owner = new Student();
        owner.setId(6L);
        byte[] pdf = certificateService.generatePdfBytes(owner, stored.getCertificateCode());
        assertTrue(pdf.length > 500);
        assertEquals("%PDF-", new String(pdf, 0, 5, StandardCharsets.US_ASCII));

        Student stranger = new Student();
        stranger.setId(99L);
        assertThrows(AuthenticationException.class,
                () -> certificateService.generatePdfBytes(stranger, stored.getCertificateCode()));
    }

    @Test
    void rejectsCertificateWhenCourseIncomplete() {
        Enrollment partial = new Enrollment();
        partial.setStatus(EnrollmentStatus.ACTIVE);
        partial.setProgressPercent(new BigDecimal("40.00"));

        when(certificateDAO.findByStudentAndCourse(6L, 1L)).thenReturn(Optional.empty());
        when(enrollmentDAO.findByStudentAndCourse(6L, 1L)).thenReturn(Optional.of(partial));

        assertThrows(ValidationException.class, () -> certificateService.issueIfCompleted(6L, 1L));
    }
}
