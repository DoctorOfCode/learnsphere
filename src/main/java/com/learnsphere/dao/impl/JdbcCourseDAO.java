package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.CourseDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.model.Course;
import com.learnsphere.model.CourseLevel;
import com.learnsphere.model.CourseStatus;
import com.learnsphere.model.Page;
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
 * JDBC implementation of {@link CourseDAO} with safe parameterized search,
 * filtering, sorting, and pagination.
 */
public class JdbcCourseDAO implements CourseDAO {

    private static final String COURSE_SELECT = """
            SELECT c.id, c.instructor_id, c.category_id, c.title, c.slug, c.subtitle, c.description,
                   c.learning_outcomes, c.level, c.status, c.thumbnail_url, c.duration_minutes,
                   c.price, c.max_seats, c.language, c.created_at, c.updated_at,
                   u.full_name AS instructor_name, u.headline AS instructor_headline,
                   cat.name AS category_name, cat.slug AS category_slug,
                   COALESCE(e_cnt.enrolled_count, 0) AS enrolled_count,
                   COALESCE(rev.avg_rating, 0.0) AS average_rating,
                   COALESCE(rev.review_count, 0) AS review_count,
                   COALESCE(les.lesson_count, 0) AS lesson_count
            FROM courses c
            JOIN users u ON c.instructor_id = u.id
            JOIN categories cat ON c.category_id = cat.id
            LEFT JOIN (
                SELECT course_id, COUNT(*) AS enrolled_count
                FROM enrollments
                WHERE status IN ('ACTIVE', 'COMPLETED')
                GROUP BY course_id
            ) e_cnt ON e_cnt.course_id = c.id
            LEFT JOIN (
                SELECT course_id, AVG(rating) AS avg_rating, COUNT(*) AS review_count
                FROM reviews
                GROUP BY course_id
            ) rev ON rev.course_id = c.id
            LEFT JOIN (
                SELECT s.course_id, COUNT(l.id) AS lesson_count
                FROM sections s
                JOIN lessons l ON l.section_id = s.id
                GROUP BY s.course_id
            ) les ON les.course_id = c.id
            """;

    @Override
    public Optional<Course> findById(Long id) {
        String sql = COURSE_SELECT + " WHERE c.id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch course by id: " + id, ex);
        }
    }

    @Override
    public Optional<Course> findBySlug(String slug) {
        String sql = COURSE_SELECT + " WHERE c.slug = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, slug);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch course by slug: " + slug, ex);
        }
    }

    @Override
    public List<Course> findAll() {
        return findAllForAdmin();
    }

    @Override
    public List<Course> findAllForAdmin() {
        String sql = COURSE_SELECT + " ORDER BY c.created_at DESC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Course> results = new ArrayList<>();
            while (rs.next()) {
                results.add(mapRow(rs));
            }
            return results;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load courses", ex);
        }
    }

    @Override
    public Page<Course> searchPublished(String query, Long categoryId, CourseLevel level, String sortBy, int page, int size) {
        StringBuilder where = new StringBuilder(" WHERE c.status = 'PUBLISHED'");
        List<Object> params = new ArrayList<>();

        if (query != null && !query.isBlank()) {
            where.append(" AND (LOWER(c.title) LIKE ? OR LOWER(c.subtitle) LIKE ? OR LOWER(c.description) LIKE ?)");
            String like = "%" + query.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (categoryId != null && categoryId > 0) {
            where.append(" AND c.category_id = ?");
            params.add(categoryId);
        }
        if (level != null) {
            where.append(" AND c.level = ?");
            params.add(level.name());
        }

        String countSql = "SELECT COUNT(*) FROM courses c " + where;
        long total = 0L;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement countPs = conn.prepareStatement(countSql)) {
            bindParams(countPs, params);
            try (ResultSet rs = countPs.executeQuery()) {
                if (rs.next()) {
                    total = rs.getLong(1);
                }
            }

            String orderClause = resolveOrderClause(sortBy);
            String dataSql = COURSE_SELECT + where + " " + orderClause + " LIMIT ? OFFSET ?";
            List<Course> items = new ArrayList<>();
            try (PreparedStatement dataPs = conn.prepareStatement(dataSql)) {
                int idx = bindParams(dataPs, params);
                int safePage = Math.max(1, page);
                int safeSize = Math.max(1, Math.min(50, size));
                dataPs.setInt(idx++, safeSize);
                dataPs.setInt(idx, (safePage - 1) * safeSize);
                try (ResultSet rs = dataPs.executeQuery()) {
                    while (rs.next()) {
                        items.add(mapRow(rs));
                    }
                }
            }
            return new Page<>(items, page, size, total);
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to search courses", ex);
        }
    }

    @Override
    public List<Course> findFeaturedPublished(int limit) {
        String sql = COURSE_SELECT + " WHERE c.status = 'PUBLISHED' ORDER BY enrolled_count DESC, average_rating DESC LIMIT ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                List<Course> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load featured courses", ex);
        }
    }

    @Override
    public List<Course> findByInstructor(long instructorId) {
        String sql = COURSE_SELECT + " WHERE c.instructor_id = ? ORDER BY c.updated_at DESC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, instructorId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Course> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load instructor courses", ex);
        }
    }

    @Override
    public List<Course> findPublishedByCategory(long categoryId) {
        String sql = COURSE_SELECT + " WHERE c.status = 'PUBLISHED' AND c.category_id = ? ORDER BY average_rating DESC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Course> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load category courses", ex);
        }
    }

    @Override
    public Course save(Course entity) {
        String sql = """
                INSERT INTO courses (instructor_id, category_id, title, slug, subtitle, description,
                                     learning_outcomes, level, status, thumbnail_url, duration_minutes,
                                     price, max_seats, language)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, entity.getInstructorId());
            ps.setLong(2, entity.getCategoryId());
            ps.setString(3, entity.getTitle());
            ps.setString(4, entity.getSlug());
            ps.setString(5, entity.getSubtitle());
            ps.setString(6, entity.getDescription());
            ps.setString(7, entity.getLearningOutcomes());
            ps.setString(8, entity.getLevel().name());
            ps.setString(9, entity.getStatus().name());
            ps.setString(10, entity.getThumbnailUrl());
            ps.setInt(11, entity.getDurationMinutes());
            ps.setBigDecimal(12, entity.getPrice());
            ps.setInt(13, entity.getMaxSeats());
            ps.setString(14, entity.getLanguage());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getLong(1));
                }
            }
            return entity;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to create course", ex);
        }
    }

    @Override
    public void update(Course entity) {
        String sql = """
                UPDATE courses
                SET category_id = ?, title = ?, subtitle = ?, description = ?, learning_outcomes = ?,
                    level = ?, status = ?, thumbnail_url = ?, price = ?, max_seats = ?, language = ?
                WHERE id = ?
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, entity.getCategoryId());
            ps.setString(2, entity.getTitle());
            ps.setString(3, entity.getSubtitle());
            ps.setString(4, entity.getDescription());
            ps.setString(5, entity.getLearningOutcomes());
            ps.setString(6, entity.getLevel().name());
            ps.setString(7, entity.getStatus().name());
            ps.setString(8, entity.getThumbnailUrl());
            ps.setBigDecimal(9, entity.getPrice());
            ps.setInt(10, entity.getMaxSeats());
            ps.setString(11, entity.getLanguage());
            ps.setLong(12, entity.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update course", ex);
        }
    }

    @Override
    public void updateStatus(long courseId, CourseStatus status) {
        String sql = "UPDATE courses SET status = ? WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, courseId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update course status", ex);
        }
    }

    @Override
    public void updateDurationMinutes(long courseId, int durationMinutes) {
        String sql = "UPDATE courses SET duration_minutes = ? WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(0, durationMinutes));
            ps.setLong(2, courseId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update course duration", ex);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete course", ex);
        }
    }

    @Override
    public long countPublished() {
        String sql = "SELECT COUNT(*) FROM courses WHERE status = 'PUBLISHED'";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count published courses", ex);
        }
    }

    private static int bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        int idx = 1;
        for (Object param : params) {
            ps.setObject(idx++, param);
        }
        return idx;
    }

    private static String resolveOrderClause(String sortBy) {
        if (sortBy == null) {
            return "ORDER BY enrolled_count DESC, c.created_at DESC";
        }
        return switch (sortBy) {
            case "rating" -> "ORDER BY average_rating DESC, review_count DESC";
            case "newest" -> "ORDER BY c.created_at DESC";
            case "price_asc" -> "ORDER BY c.price ASC, c.created_at DESC";
            case "title" -> "ORDER BY c.title ASC";
            default -> "ORDER BY enrolled_count DESC, average_rating DESC";
        };
    }

    private Course mapRow(ResultSet rs) throws SQLException {
        Course course = Course.builder()
                .id(rs.getLong("id"))
                .instructorId(rs.getLong("instructor_id"))
                .categoryId(rs.getLong("category_id"))
                .title(rs.getString("title"))
                .slug(rs.getString("slug"))
                .subtitle(rs.getString("subtitle"))
                .description(rs.getString("description"))
                .learningOutcomes(rs.getString("learning_outcomes"))
                .level(CourseLevel.fromString(rs.getString("level")))
                .status(CourseStatus.fromString(rs.getString("status")))
                .thumbnailUrl(rs.getString("thumbnail_url"))
                .durationMinutes(rs.getInt("duration_minutes"))
                .price(rs.getBigDecimal("price"))
                .maxSeats(rs.getInt("max_seats"))
                .language(rs.getString("language"))
                .instructorName(rs.getString("instructor_name"))
                .categoryName(rs.getString("category_name"))
                .build();
        course.setInstructorHeadline(rs.getString("instructor_headline"));
        course.setCategorySlug(rs.getString("category_slug"));
        course.setEnrolledCount(rs.getInt("enrolled_count"));
        course.setAverageRating(Math.round(rs.getDouble("average_rating") * 10.0) / 10.0);
        course.setReviewCount(rs.getInt("review_count"));
        course.setLessonCount(rs.getInt("lesson_count"));
        Timestamp created = rs.getTimestamp("created_at");
        course.setCreatedAt(created == null ? null : created.toInstant());
        Timestamp updated = rs.getTimestamp("updated_at");
        course.setUpdatedAt(updated == null ? null : updated.toInstant());
        return course;
    }
}
