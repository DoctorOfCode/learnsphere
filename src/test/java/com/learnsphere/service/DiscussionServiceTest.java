package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.DiscussionDAO;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.model.Course;
import com.learnsphere.model.CourseStatus;
import com.learnsphere.model.Discussion;
import com.learnsphere.model.Instructor;
import com.learnsphere.model.Notification;
import com.learnsphere.model.Reply;
import com.learnsphere.model.Student;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DiscussionServiceTest {

    @Mock private DiscussionDAO discussionDAO;
    @Mock private CourseDAO courseDAO;
    @Mock private NotificationDispatcher dispatcher;
    @Mock private GamificationService gamificationService;

    private DiscussionService discussionService;

    @BeforeEach
    void setUp() {
        discussionService = new DiscussionService(discussionDAO, courseDAO, dispatcher, gamificationService);
    }

    @Test
    void postsThreadReplyAndAcceptsAnswerAndBlocksDraftCourses() {
        Student student = new Student();
        student.setId(6L);
        student.setFullName("Alex");

        Instructor instructor = new Instructor();
        instructor.setId(2L);
        instructor.setFullName("Marcus");

        Course draft = Course.builder().id(1L).instructorId(2L).title("Java").status(CourseStatus.DRAFT).build();
        when(courseDAO.findById(1L)).thenReturn(Optional.of(draft));
        assertThrows(AuthenticationException.class,
                () -> discussionService.createThread(student, 1L, "Question", "Details here"));

        Course published = Course.builder().id(1L).instructorId(2L).title("Java").status(CourseStatus.PUBLISHED).build();
        when(courseDAO.findById(1L)).thenReturn(Optional.of(published));
        when(discussionDAO.saveDiscussion(any())).thenAnswer(inv -> {
            Discussion d = inv.getArgument(0);
            d.setId(12L);
            d.setCourseId(1L);
            return d;
        });

        Discussion created = discussionService.createThread(student, 1L, "Question", "Details here");
        assertEquals(12L, created.getId());
        verify(dispatcher).publish(any(Notification.class));
        verify(gamificationService).evaluateBadges(6L, null);

        when(discussionDAO.findById(12L)).thenReturn(Optional.of(created));
        when(discussionDAO.saveReply(any())).thenAnswer(inv -> {
            Reply r = inv.getArgument(0);
            r.setId(55L);
            return r;
        });

        Reply reply = discussionService.postReply(instructor, 12L, "Answer details");
        assertEquals(55L, reply.getId());

        discussionService.acceptReply(student, 12L, 55L);
        verify(discussionDAO).markAcceptedReply(12L, 55L);
    }
}
