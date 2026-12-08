package com.learnsphere.service;

import com.learnsphere.dao.CertificateDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.exception.ResourceNotFoundException;
import com.learnsphere.exception.ValidationException;
import com.learnsphere.model.Certificate;
import com.learnsphere.model.Enrollment;
import com.learnsphere.model.EnrollmentStatus;
import com.learnsphere.model.Notification;
import com.learnsphere.model.NotificationType;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.User;
import com.learnsphere.util.PdfCertificateUtil;
import java.time.Instant;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Issues verifiable completion certificates and generates OpenPDF downloads.
 */
public class CertificateService {

    private final CertificateDAO certificateDAO;
    private final EnrollmentDAO enrollmentDAO;
    private final NotificationDispatcher dispatcher;

    public CertificateService(CertificateDAO certificateDAO, EnrollmentDAO enrollmentDAO,
                              NotificationDispatcher dispatcher) {
        this.certificateDAO = certificateDAO;
        this.enrollmentDAO = enrollmentDAO;
        this.dispatcher = dispatcher;
    }

    /**
     * Issues a certificate idempotently once a student reaches 100% completion.
     */
    public Certificate issueIfCompleted(long studentId, long courseId) {
        Optional<Certificate> existing = certificateDAO.findByStudentAndCourse(studentId, courseId);
        if (existing.isPresent()) {
            return existing.get();
        }
        Enrollment enrollment = enrollmentDAO.findByStudentAndCourse(studentId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found."));
        if (enrollment.getStatus() != EnrollmentStatus.COMPLETED
                && enrollment.getProgressPercent().doubleValue() < 100.0) {
            throw new ValidationException("Complete 100% of lessons to unlock your certificate.");
        }

        Certificate cert = new Certificate();
        cert.setStudentId(studentId);
        cert.setCourseId(courseId);
        cert.setCertificateCode("LS-" + Year.now().getValue() + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        cert.setIssuedAt(Instant.now());
        Certificate saved = certificateDAO.save(cert);

        dispatcher.publish(new Notification(
                studentId,
                "Certificate Ready!",
                "Congratulations on completing \"" + enrollment.getCourseTitle() + "\". Your PDF certificate is ready.",
                NotificationType.COURSE,
                "/certificates"
        ));
        return certificateDAO.findByCode(saved.getCertificateCode()).orElse(saved);
    }

    public List<Certificate> getStudentCertificates(long studentId) {
        return certificateDAO.findByStudent(studentId);
    }

    public Optional<Certificate> verifyByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return certificateDAO.findByCode(code.trim());
    }

    public byte[] generatePdfBytes(User requester, String code) {
        Certificate cert = certificateDAO.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found."));
        if (requester.getRoleType() != RoleType.ADMIN && cert.getStudentId() != requester.getId()) {
            throw new AuthenticationException("You do not have permission to download this certificate.", 403);
        }
        return PdfCertificateUtil.renderCertificatePdf(cert);
    }
}
