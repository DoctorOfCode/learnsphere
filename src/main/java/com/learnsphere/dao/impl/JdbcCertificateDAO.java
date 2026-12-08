package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.CertificateDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.model.Certificate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link CertificateDAO}.
 */
public class JdbcCertificateDAO implements CertificateDAO {

    private static final String BASE_SELECT = """
            SELECT cert.id, cert.student_id, cert.course_id, cert.certificate_code, cert.issued_at,
                   stu.full_name AS student_name,
                   c.title AS course_title, c.duration_minutes AS course_duration,
                   inst.full_name AS instructor_name
            FROM certificates cert
            JOIN users stu ON cert.student_id = stu.id
            JOIN courses c ON cert.course_id = c.id
            JOIN users inst ON c.instructor_id = inst.id
            """;

    @Override
    public Optional<Certificate> findByCode(String code) {
        String sql = BASE_SELECT + " WHERE cert.certificate_code = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch certificate by code", ex);
        }
    }

    @Override
    public Optional<Certificate> findByStudentAndCourse(long studentId, long courseId) {
        String sql = BASE_SELECT + " WHERE cert.student_id = ? AND cert.course_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to check certificate", ex);
        }
    }

    @Override
    public List<Certificate> findByStudent(long studentId) {
        String sql = BASE_SELECT + " WHERE cert.student_id = ? ORDER BY cert.issued_at DESC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Certificate> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load student certificates", ex);
        }
    }

    @Override
    public Certificate save(Certificate certificate) {
        String sql = "INSERT INTO certificates (student_id, course_id, certificate_code) VALUES (?, ?, ?)";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, certificate.getStudentId());
            ps.setLong(2, certificate.getCourseId());
            ps.setString(3, certificate.getCertificateCode());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    certificate.setId(keys.getLong(1));
                }
            }
            return certificate;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to save certificate", ex);
        }
    }

    private Certificate mapRow(ResultSet rs) throws SQLException {
        Certificate c = new Certificate();
        c.setId(rs.getLong("id"));
        c.setStudentId(rs.getLong("student_id"));
        c.setCourseId(rs.getLong("course_id"));
        c.setCertificateCode(rs.getString("certificate_code"));
        Timestamp issued = rs.getTimestamp("issued_at");
        c.setIssuedAt(issued == null ? null : issued.toInstant());
        c.setStudentName(rs.getString("student_name"));
        c.setCourseTitle(rs.getString("course_title"));
        c.setCourseDurationMinutes(rs.getInt("course_duration"));
        c.setInstructorName(rs.getString("instructor_name"));
        return c;
    }
}
