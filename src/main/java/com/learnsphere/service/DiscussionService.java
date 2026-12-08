package com.learnsphere.service;

import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.DiscussionDAO;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.exception.ResourceNotFoundException;
import com.learnsphere.model.Course;
import com.learnsphere.model.Discussion;
import com.learnsphere.model.Notification;
import com.learnsphere.model.NotificationType;
import com.learnsphere.model.Reply;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.User;
import com.learnsphere.util.ValidationUtil;
import java.util.List;

/**
 * Manages course Q&A discussion threads, replies, accepted answers, and community badges.
 */
public class DiscussionService {

    private final DiscussionDAO discussionDAO;
    private final CourseDAO courseDAO;
    private final NotificationDispatcher dispatcher;
    private final GamificationService gamificationService;

    public DiscussionService(DiscussionDAO discussionDAO, CourseDAO courseDAO,
                             NotificationDispatcher dispatcher, GamificationService gamificationService) {
        this.discussionDAO = discussionDAO;
        this.courseDAO = courseDAO;
        this.dispatcher = dispatcher;
        this.gamificationService = gamificationService;
    }

    public List<Discussion> getCourseDiscussions(long courseId) {
        return discussionDAO.findByCourseId(courseId);
    }

    public Discussion createThread(User author, long courseId, String title, String body) {
        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        boolean canParticipate = course.isPublished()
                || author.getRoleType() == RoleType.ADMIN
                || course.getInstructorId() == author.getId();
        if (!canParticipate) {
            throw new AuthenticationException("Discussions are closed for unpublished courses.", 403);
        }
        String cleanTitle = ValidationUtil.requireNonBlank(title, "title", 200);
        String cleanBody = ValidationUtil.requireNonBlank(body, "body", 4000);

        Discussion d = new Discussion();
        d.setCourseId(courseId);
        d.setAuthorId(author.getId());
        d.setTitle(cleanTitle);
        d.setBody(cleanBody);
        Discussion saved = discussionDAO.saveDiscussion(d);

        if (course.getInstructorId() != author.getId()) {
            dispatcher.publish(new Notification(
                    course.getInstructorId(),
                    "New Q&A in " + course.getTitle(),
                    author.getFullName() + " asked: " + cleanTitle,
                    NotificationType.DISCUSSION,
                    "/course?id=" + courseId + "#discussions"
            ));
        }
        gamificationService.evaluateBadges(author.getId(), null);
        return saved;
    }

    public Reply postReply(User author, long discussionId, String body) {
        Discussion discussion = discussionDAO.findById(discussionId)
                .orElseThrow(() -> new ResourceNotFoundException("Discussion thread not found."));
        Course course = courseDAO.findById(discussion.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        boolean canParticipate = course.isPublished()
                || author.getRoleType() == RoleType.ADMIN
                || course.getInstructorId() == author.getId();
        if (!canParticipate) {
            throw new AuthenticationException("Discussions are closed for unpublished courses.", 403);
        }
        String cleanBody = ValidationUtil.requireNonBlank(body, "body", 4000);

        Reply reply = new Reply();
        reply.setDiscussionId(discussionId);
        reply.setAuthorId(author.getId());
        reply.setBody(cleanBody);
        Reply saved = discussionDAO.saveReply(reply);

        if (discussion.getAuthorId() != author.getId()) {
            dispatcher.publish(new Notification(
                    discussion.getAuthorId(),
                    "New Reply to Your Question",
                    author.getFullName() + " replied to \"" + discussion.getTitle() + "\".",
                    NotificationType.DISCUSSION,
                    "/course?id=" + discussion.getCourseId() + "#discussions"
            ));
        }
        return saved;
    }

    public void acceptReply(User actor, long discussionId, long replyId) {
        Discussion discussion = discussionDAO.findById(discussionId)
                .orElseThrow(() -> new ResourceNotFoundException("Discussion not found."));
        Course course = courseDAO.findById(discussion.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));

        boolean isOwnerOrInstructor = actor.getRoleType() == RoleType.ADMIN
                || discussion.getAuthorId() == actor.getId()
                || course.getInstructorId() == actor.getId();
        if (!isOwnerOrInstructor) {
            throw new AuthenticationException("Forbidden", 403);
        }
        discussionDAO.markAcceptedReply(discussionId, replyId);
    }
}
