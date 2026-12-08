package com.learnsphere.dao;

import com.learnsphere.model.Discussion;
import com.learnsphere.model.Reply;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for course Q&A {@link Discussion} threads and {@link Reply} items.
 */
public interface DiscussionDAO {

    List<Discussion> findByCourseId(long courseId);

    Optional<Discussion> findById(long discussionId);

    Discussion saveDiscussion(Discussion discussion);

    Reply saveReply(Reply reply);

    void markResolved(long discussionId, boolean resolved);

    void markAcceptedReply(long discussionId, long replyId);

    int countByUser(long userId);
}
