package com.learnsphere.dao;

import com.learnsphere.model.Certificate;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for verifiable course completion {@link Certificate} records.
 */
public interface CertificateDAO {

    Optional<Certificate> findByCode(String code);

    Optional<Certificate> findByStudentAndCourse(long studentId, long courseId);

    List<Certificate> findByStudent(long studentId);

    Certificate save(Certificate certificate);
}
