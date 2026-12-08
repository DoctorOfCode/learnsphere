package com.learnsphere.service;

import com.learnsphere.dao.CategoryDAO;
import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.LessonDAO;
import com.learnsphere.dao.SectionDAO;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.exception.ResourceNotFoundException;
import com.learnsphere.exception.ValidationException;
import com.learnsphere.model.Category;
import com.learnsphere.model.Course;
import com.learnsphere.model.CourseLevel;
import com.learnsphere.model.CourseStatus;
import com.learnsphere.model.Lesson;
import com.learnsphere.model.LessonType;
import com.learnsphere.model.Page;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.Section;
import com.learnsphere.model.User;
import com.learnsphere.util.ValidationUtil;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Manages course catalog queries, LRU caching, curriculum editing, and publication workflows.
 */
public class CourseService {

    private final CourseDAO courseDAO;
    private final CategoryDAO categoryDAO;
    private final SectionDAO sectionDAO;
    private final LessonDAO lessonDAO;
    private final CacheManager cacheManager;

    public CourseService(CourseDAO courseDAO, CategoryDAO categoryDAO, SectionDAO sectionDAO,
                         LessonDAO lessonDAO, CacheManager cacheManager) {
        this.courseDAO = courseDAO;
        this.categoryDAO = categoryDAO;
        this.sectionDAO = sectionDAO;
        this.lessonDAO = lessonDAO;
        this.cacheManager = cacheManager;
    }

    public Page<Course> searchCatalog(String query, Long categoryId, String levelStr, String sortBy, int page, int size) {
        CourseLevel level = null;
        if (levelStr != null && !levelStr.isBlank()) {
            try {
                level = CourseLevel.fromString(levelStr);
            } catch (IllegalArgumentException ignored) {
                level = null;
            }
        }
        return courseDAO.searchPublished(query, categoryId, level, sortBy, page, size);
    }

    public List<Category> listCategories() {
        List<Category> cached = cacheManager.getCategories();
        if (cached != null) {
            return cached;
        }
        List<Category> categories = categoryDAO.findAllWithCourseCounts();
        cacheManager.putCategories(categories);
        return categories;
    }

    public List<Course> getFeaturedCourses(int limit) {
        List<Course> cached = cacheManager.getFeaturedCourses();
        if (cached != null && cached.size() >= limit) {
            return cached.subList(0, limit);
        }
        List<Course> featured = courseDAO.findFeaturedPublished(limit);
        cacheManager.putFeaturedCourses(featured);
        return featured;
    }

    public Course getCourseWithCurriculum(long courseId) {
        return cacheManager.getCourse(courseId).orElseGet(() -> {
            Course course = courseDAO.findById(courseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
            attachCurriculum(course);
            cacheManager.putCourse(course);
            return course;
        });
    }

    public Course getCourseBySlugWithCurriculum(String slug) {
        return cacheManager.getCourseBySlug(slug).orElseGet(() -> {
            Course course = courseDAO.findBySlug(slug)
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
            attachCurriculum(course);
            cacheManager.putCourse(course);
            return course;
        });
    }

    /**
     * Loads a course for public display while blocking unauthorized access to DRAFT/ARCHIVED courses.
     */
    public Course getVisibleCourse(User viewer, Long courseId, String slug) {
        Course course = (slug != null && !slug.isBlank())
                ? getCourseBySlugWithCurriculum(slug.trim())
                : getCourseWithCurriculum(courseId);
        boolean canViewUnpublished = viewer != null
                && (viewer.getRoleType() == RoleType.ADMIN || course.getInstructorId() == viewer.getId());
        if (!course.isPublished() && !canViewUnpublished) {
            throw new ResourceNotFoundException("Course not found.");
        }
        return course;
    }

    /**
     * Loads a course for Course Builder editing only if the actor owns it or is an Admin.
     */
    public Course getCourseForEditing(User actor, long courseId) {
        Course course = getCourseWithCurriculum(courseId);
        verifyCourseOwnership(actor, course);
        return course;
    }

    private void attachCurriculum(Course course) {
        List<Section> sections = sectionDAO.findByCourseId(course.getId());
        List<Lesson> allLessons = lessonDAO.findByCourseId(course.getId());
        Map<Long, List<Lesson>> bySection = allLessons.stream()
                .collect(Collectors.groupingBy(Lesson::getSectionId));
        for (Section s : sections) {
            s.setLessons(bySection.getOrDefault(s.getId(), List.of()));
        }
        course.setSections(sections);
    }

    public List<Course> getInstructorCourses(long instructorId) {
        return courseDAO.findByInstructor(instructorId);
    }

    public List<Course> getAllCoursesForAdmin() {
        return courseDAO.findAllForAdmin();
    }

    public Course createCourse(User actor, long categoryId, String title, String subtitle, String description,
                               String learningOutcomes, CourseLevel level, BigDecimal price,
                               int maxSeats, String thumbnailUrl) {
        String cleanTitle = ValidationUtil.requireNonBlank(title, "title", 180);
        String cleanSubtitle = ValidationUtil.requireNonBlank(subtitle, "subtitle", 300);
        String cleanDescription = ValidationUtil.requireNonBlank(description, "description", 5000);
        if (!ValidationUtil.isSafeHttpUrl(thumbnailUrl)) {
            throw new ValidationException("Invalid thumbnail URL.");
        }
        String thumb = (thumbnailUrl == null || thumbnailUrl.isBlank())
                ? "/assets/images/courses/java-systems.svg"
                : thumbnailUrl.trim();

        String baseSlug = ValidationUtil.toSlug(cleanTitle);
        String slug = courseDAO.findBySlug(baseSlug).isPresent()
                ? baseSlug + "-" + (System.currentTimeMillis() % 10000)
                : baseSlug;

        Course course = Course.builder()
                .instructorId(actor.getId())
                .categoryId(categoryId)
                .title(cleanTitle)
                .slug(slug)
                .subtitle(cleanSubtitle)
                .description(cleanDescription)
                .learningOutcomes(learningOutcomes == null ? "" : learningOutcomes.trim())
                .level(level == null ? CourseLevel.BEGINNER : level)
                .status(CourseStatus.DRAFT)
                .thumbnailUrl(thumb)
                .price(price == null || price.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : price)
                .maxSeats(Math.max(1, maxSeats))
                .build();

        Course saved = courseDAO.save(course);
        cacheManager.invalidateCourse(saved.getId(), saved.getSlug());
        return saved;
    }

    public Course updateCourse(User actor, long courseId, long categoryId, String title, String subtitle,
                               String description, String learningOutcomes, CourseLevel level,
                               CourseStatus status, BigDecimal price, int maxSeats, String thumbnailUrl) {
        Course existing = courseDAO.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        verifyCourseOwnership(actor, existing);

        if (thumbnailUrl != null && !thumbnailUrl.isBlank() && !ValidationUtil.isSafeHttpUrl(thumbnailUrl)) {
            throw new ValidationException("Invalid thumbnail URL.");
        }

        existing.setCategoryId(categoryId);
        existing.setTitle(ValidationUtil.requireNonBlank(title, "title", 180));
        existing.setSubtitle(ValidationUtil.requireNonBlank(subtitle, "subtitle", 300));
        existing.setDescription(ValidationUtil.requireNonBlank(description, "description", 5000));
        existing.setLearningOutcomes(learningOutcomes == null ? "" : learningOutcomes.trim());
        existing.setLevel(level == null ? existing.getLevel() : level);
        existing.setStatus(status == null ? existing.getStatus() : status);
        existing.setPrice(price == null || price.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : price);
        existing.setMaxSeats(Math.max(1, maxSeats));
        if (thumbnailUrl != null && !thumbnailUrl.isBlank()) {
            existing.setThumbnailUrl(thumbnailUrl.trim());
        }

        courseDAO.update(existing);
        cacheManager.invalidateCourse(existing.getId(), existing.getSlug());
        return getCourseWithCurriculum(courseId);
    }

    public void updateCourseStatus(User actor, long courseId, CourseStatus status) {
        Course existing = courseDAO.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        verifyCourseOwnership(actor, existing);
        courseDAO.updateStatus(courseId, status);
        cacheManager.invalidateCourse(courseId, existing.getSlug());
    }

    public Section addSection(User actor, long courseId, String title) {
        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        verifyCourseOwnership(actor, course);
        Section section = new Section();
        section.setCourseId(courseId);
        section.setTitle(ValidationUtil.requireNonBlank(title, "sectionTitle", 180));
        section.setSortOrder(sectionDAO.nextSortOrder(courseId));
        Section saved = sectionDAO.save(section);
        cacheManager.invalidateCourse(courseId, course.getSlug());
        return saved;
    }

    public Lesson addLesson(User actor, long courseId, long sectionId, String title, LessonType type,
                            String videoUrl, String contentBody, String resourceUrl,
                            int durationMinutes, boolean preview) {
        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        verifyCourseOwnership(actor, course);

        Section section = sectionDAO.findById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found."));
        if (section.getCourseId() != courseId) {
            throw new ValidationException("Section does not belong to this course.");
        }
        if (!ValidationUtil.isSafeHttpUrl(videoUrl) || !ValidationUtil.isSafeHttpUrl(resourceUrl)) {
            throw new ValidationException("Video and resource links must use HTTP or HTTPS.");
        }

        Lesson lesson = new Lesson();
        lesson.setSectionId(sectionId);
        lesson.setTitle(ValidationUtil.requireNonBlank(title, "lessonTitle", 180));
        lesson.setLessonType(type == null ? LessonType.VIDEO : type);
        lesson.setVideoUrl(videoUrl == null ? null : videoUrl.trim());
        lesson.setContentBody(contentBody == null ? null : contentBody.trim());
        lesson.setResourceUrl(resourceUrl == null ? null : resourceUrl.trim());
        lesson.setDurationSeconds(Math.max(60, durationMinutes * 60));
        lesson.setSortOrder(lessonDAO.nextSortOrder(sectionId));
        lesson.setPreview(preview);

        Lesson saved = lessonDAO.save(lesson);
        int totalSeconds = lessonDAO.sumDurationSecondsByCourseId(courseId);
        courseDAO.updateDurationMinutes(courseId, Math.max(1, totalSeconds / 60));
        cacheManager.invalidateCourse(courseId, course.getSlug());
        return saved;
    }

    public void deleteLesson(User actor, long courseId, long lessonId) {
        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        verifyCourseOwnership(actor, course);

        Lesson lesson = lessonDAO.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found."));
        Section section = sectionDAO.findById(lesson.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found."));
        if (section.getCourseId() != courseId) {
            throw new AuthenticationException("Lesson does not belong to this course.", 403);
        }

        lessonDAO.deleteById(lessonId);
        int totalSeconds = lessonDAO.sumDurationSecondsByCourseId(courseId);
        courseDAO.updateDurationMinutes(courseId, totalSeconds / 60);
        cacheManager.invalidateCourse(courseId, course.getSlug());
    }

    private void verifyCourseOwnership(User actor, Course course) {
        if (actor.getRoleType() != RoleType.ADMIN && course.getInstructorId() != actor.getId()) {
            throw new AuthenticationException("You do not have permission to modify this course.", 403);
        }
    }
}
