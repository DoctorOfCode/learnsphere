package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

import com.learnsphere.dao.NotificationDAO;
import com.learnsphere.dao.TokenDAO;
import com.learnsphere.model.Category;
import com.learnsphere.model.Course;
import com.learnsphere.model.Notification;
import com.learnsphere.model.NotificationType;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrencyServicesTest {

    @Mock private NotificationDAO notificationDAO;
    @Mock private TokenDAO tokenDAO;

    @Test
    void dispatchesNotificationsAsynchronouslyViaBlockingQueue() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(inv -> {
            latch.countDown();
            return null;
        }).when(notificationDAO).saveBatch(anyList());

        NotificationDispatcher dispatcher = new NotificationDispatcher(notificationDAO);
        dispatcher.start();
        dispatcher.publish(new Notification(6L, "Hello", "Async test", NotificationType.SYSTEM, "/"));

        assertTrue(latch.await(3, TimeUnit.SECONDS));
        verify(notificationDAO).saveBatch(anyList());
        dispatcher.shutdown();
    }

    @Test
    void cachesCategoriesFeaturedAndCourseBySlugWithInvalidation() {
        CacheManager cm = new CacheManager(16, 300);
        Category cat = new Category();
        cat.setId(1L);
        cat.setName("Programming");
        cm.putCategories(List.of(cat));
        assertEquals(1, cm.getCategories().size());

        Course c = Course.builder().id(5L).slug("java-5").title("Java 5").build();
        cm.putCourse(c);
        cm.putFeaturedCourses(List.of(c));
        assertTrue(cm.getCourseBySlug("java-5").isPresent());
        assertEquals(1, cm.getFeaturedCourses().size());

        cm.invalidateCourse(5L, "java-5");
        assertTrue(cm.getCourseBySlug("java-5").isEmpty());
        assertNull(cm.getFeaturedCourses());

        cm.clearAll();
        assertTrue(cm.getCourse(5L).isEmpty());
    }

    @Test
    void startsAndShutsDownMaintenanceSchedulerCleanly() {
        MaintenanceScheduler scheduler = new MaintenanceScheduler(tokenDAO, new CacheManager(8, 60));
        scheduler.start();
        assertDoesNotThrow(scheduler::shutdown);
    }
}
