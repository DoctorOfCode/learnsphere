package com.learnsphere.model;

import com.learnsphere.util.YouTubeUtil;

/**
 * Individual instructional unit supporting video embeds, markdown/text notes,
 * downloadable resources, and linked quizzes.
 */
public class Lesson {

    private long id;
    private long sectionId;
    private String title;
    private LessonType lessonType = LessonType.VIDEO;
    private String videoUrl;
    private String contentBody;
    private String resourceUrl;
    private int durationSeconds;
    private int sortOrder;
    private boolean preview;
    private boolean completed;

    public String getYoutubeEmbedUrl() {
        return YouTubeUtil.toEmbedUrl(videoUrl);
    }

    public boolean isEmbeddableVideo() {
        return YouTubeUtil.extractVideoId(videoUrl) != null;
    }

    public String getFormattedDuration() {
        int mins = Math.max(1, durationSeconds / 60);
        return mins + " min";
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getSectionId() {
        return sectionId;
    }

    public void setSectionId(long sectionId) {
        this.sectionId = sectionId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LessonType getLessonType() {
        return lessonType;
    }

    public void setLessonType(LessonType lessonType) {
        this.lessonType = lessonType;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public String getContentBody() {
        return contentBody;
    }

    public void setContentBody(String contentBody) {
        this.contentBody = contentBody;
    }

    public String getResourceUrl() {
        return resourceUrl;
    }

    public void setResourceUrl(String resourceUrl) {
        this.resourceUrl = resourceUrl;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public boolean isPreview() {
        return preview;
    }

    public void setPreview(boolean preview) {
        this.preview = preview;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
