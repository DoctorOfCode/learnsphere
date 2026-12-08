package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.learnsphere.dao.CategoryDAO;
import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.LessonDAO;
import com.learnsphere.dao.SectionDAO;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.model.Course;
import com.learnsphere.model.CourseLevel;
import com.learnsphere.model.CourseStatus;
import com.learnsphere.model.Instructor;
import com.learnsphere.model.Lesson;
import com.learnsphere.model.LessonType;
import com.learnsphere.model.Section;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock private CourseDAO courseDAO;
    @Mock private CategoryDAO categoryDAO;
    @Mock private SectionDAO sectionDAO;
    @Mock private LessonDAO lessonDAO;

    private CacheManager cacheManager;
    private CourseService courseService;

    @BeforeEach
    void setUp() {
        cacheManager = new CacheManager(64, 300);
        courseService = new CourseService(courseDAO, categoryDAO, sectionDAO, lessonDAO, cacheManager);
    }

    @Test
    void createsUpdatesAndCachesCourseWithCurriculum() {
        Instructor owner = new Instructor();
        owner.setId(2L);

        when(courseDAO.findBySlug("clean-java")).thenReturn(Optional.empty());
        when(courseDAO.save(any(Course.class))).thenAnswer(inv -> {
            Course c = inv.getArgument(0);
            c.setId(15L);
            return c;
        });

        Course created = courseService.createCourse(owner, 1L, "Clean Java", "Sub", "Desc", "Out",
                CourseLevel.INTERMEDIATE, BigDecimal.ZERO, 100, "");
        assertEquals(15L, created.getId());
        assertEquals(CourseStatus.DRAFT, created.getStatus());

        Section sec = new Section();
        sec.setId(30L);
        sec.setCourseId(15L);
        Lesson les = new Lesson();
        les.setId(50L);
        les.setSectionId(30L);
        when(courseDAO.findById(15L)).thenReturn(Optional.of(created));
        when(sectionDAO.findByCourseId(15L)).thenReturn(List.of(sec));
        when(lessonDAO.findByCourseId(15L)).thenReturn(List.of(les));

        Course firstLoad = courseService.getCourseWithCurriculum(15L);
        Course cachedLoad = courseService.getCourseWithCurriculum(15L);
        assertEquals(1, cachedLoad.getSections().size());
        verify(sectionDAO, times(1)).findByCourseId(15L);

        // Non-owner instructor blocked
        Instructor intruder = new Instructor();
        intruder.setId(99L);
        assertThrows(AuthenticationException.class, () ->
                courseService.addSection(intruder, 15L, "Hijack"));

        when(sectionDAO.findById(30L)).thenReturn(Optional.of(sec));
        when(lessonDAO.nextSortOrder(30L)).thenReturn(2);
        when(lessonDAO.save(any(Lesson.class))).thenAnswer(inv -> inv.getArgument(0));
        when(lessonDAO.sumDurationSecondsByCourseId(15L)).thenReturn(1800);

        Lesson added = courseService.addLesson(owner, 15L, 30L, "Streams", LessonType.VIDEO,
                "https://www.youtube.com/watch?v=eIrMbAQSU34", "Notes", null, 15, true);
        assertEquals("Streams", added.getTitle());
        verify(courseDAO).updateDurationMinutes(15L, 30);

        // Additional catalog, update, status, and delete checks
        when(courseDAO.searchPublished("java", 1L, CourseLevel.INTERMEDIATE, "popular", 1, 6))
                .thenReturn(new com.learnsphere.model.Page<>(List.of(created), 1, 6, 1));
        assertEquals(1, courseService.searchCatalog("java", 1L, "INTERMEDIATE", "popular", 1, 6).getTotalElements());

        com.learnsphere.model.Category cat = new com.learnsphere.model.Category();
        cat.setId(1L);
        cat.setName("Programming");
        when(categoryDAO.findAllWithCourseCounts()).thenReturn(List.of(cat));
        assertEquals(1, courseService.listCategories().size());
        assertEquals(1, courseService.listCategories().size()); // cached hit
        verify(categoryDAO, times(1)).findAllWithCourseCounts();

        when(courseDAO.findFeaturedPublished(3)).thenReturn(List.of(created));
        assertEquals(1, courseService.getFeaturedCourses(3).size());

        courseService.updateCourse(owner, 15L, 1L, "Clean Java v2", "Sub2", "Desc2", "Out2",
                CourseLevel.ADVANCED, CourseStatus.PUBLISHED, BigDecimal.TEN, 120, "/assets/images/courses/java-systems.svg");
        verify(courseDAO).update(any(Course.class));

        courseService.updateCourseStatus(owner, 15L, CourseStatus.ARCHIVED);
        verify(courseDAO).updateStatus(15L, CourseStatus.ARCHIVED);

        when(lessonDAO.findById(50L)).thenReturn(Optional.of(les));
        courseService.deleteLesson(owner, 15L, 50L);
        verify(lessonDAO).deleteById(50L);

        // Non-owner cannot inspect draft/archived course or edit another instructor's course
        created.setStatus(CourseStatus.DRAFT);
        assertThrows(com.learnsphere.exception.ResourceNotFoundException.class,
                () -> courseService.getVisibleCourse(intruder, 15L, null));
        assertThrows(AuthenticationException.class,
                () -> courseService.getCourseForEditing(intruder, 15L));
    }
}
