package com.learnsphere.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Curriculum module grouping ordered {@link Lesson} units inside a {@link Course}.
 */
public class Section {

    private long id;
    private long courseId;
    private String title;
    private int sortOrder;
    private List<Lesson> lessons = new ArrayList<>();

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCourseId() {
        return courseId;
    }

    public void setCourseId(long courseId) {
        this.courseId = courseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public List<Lesson> getLessons() {
        return lessons;
    }

    public void setLessons(List<Lesson> lessons) {
        this.lessons = lessons == null ? new ArrayList<>() : lessons;
    }
}
