package com.learnsphere.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Core course domain model constructed via the fluent {@link Builder} pattern.
 * Implements {@link Enrollable} for seat-capacity and publication checks.
 */
public class Course implements Enrollable {

    private long id;
    private long instructorId;
    private long categoryId;
    private String title;
    private String slug;
    private String subtitle;
    private String description;
    private String learningOutcomes;
    private CourseLevel level;
    private CourseStatus status;
    private String thumbnailUrl;
    private int durationMinutes;
    private BigDecimal price;
    private int maxSeats;
    private String language;
    private Instant createdAt;
    private Instant updatedAt;

    // Transient display / aggregate projections populated via joins
    private String instructorName;
    private String instructorHeadline;
    private String categoryName;
    private String categorySlug;
    private int enrolledCount;
    private double averageRating;
    private int reviewCount;
    private int lessonCount;
    private List<Section> sections = new ArrayList<>();

    public Course() {
        this.level = CourseLevel.BEGINNER;
        this.status = CourseStatus.DRAFT;
        this.price = BigDecimal.ZERO;
        this.maxSeats = 500;
        this.language = "English";
    }

    private Course(Builder builder) {
        this.id = builder.id;
        this.instructorId = builder.instructorId;
        this.categoryId = builder.categoryId;
        this.title = builder.title;
        this.slug = builder.slug;
        this.subtitle = builder.subtitle;
        this.description = builder.description;
        this.learningOutcomes = builder.learningOutcomes;
        this.level = builder.level;
        this.status = builder.status;
        this.thumbnailUrl = builder.thumbnailUrl;
        this.durationMinutes = builder.durationMinutes;
        this.price = builder.price;
        this.maxSeats = builder.maxSeats;
        this.language = builder.language;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
        this.instructorName = builder.instructorName;
        this.categoryName = builder.categoryName;
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @Override
    public int getMaxSeats() {
        return maxSeats;
    }

    public void setMaxSeats(int maxSeats) {
        this.maxSeats = maxSeats;
    }

    @Override
    public boolean isPublished() {
        return status == CourseStatus.PUBLISHED;
    }

    public List<String> getOutcomeList() {
        if (learningOutcomes == null || learningOutcomes.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(learningOutcomes.split("\\r?\\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public String getFormattedDuration() {
        int hours = durationMinutes / 60;
        int mins = durationMinutes % 60;
        if (hours == 0) {
            return mins + "m";
        }
        return mins == 0 ? hours + "h" : hours + "h " + mins + "m";
    }

    public boolean isFree() {
        return price == null || price.compareTo(BigDecimal.ZERO) <= 0;
    }

    public long getInstructorId() {
        return instructorId;
    }

    public void setInstructorId(long instructorId) {
        this.instructorId = instructorId;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLearningOutcomes() {
        return learningOutcomes;
    }

    public void setLearningOutcomes(String learningOutcomes) {
        this.learningOutcomes = learningOutcomes;
    }

    public CourseLevel getLevel() {
        return level;
    }

    public void setLevel(CourseLevel level) {
        this.level = level;
    }

    public CourseStatus getStatus() {
        return status;
    }

    public void setStatus(CourseStatus status) {
        this.status = status;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public void setInstructorName(String instructorName) {
        this.instructorName = instructorName;
    }

    public String getInstructorHeadline() {
        return instructorHeadline;
    }

    public void setInstructorHeadline(String instructorHeadline) {
        this.instructorHeadline = instructorHeadline;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategorySlug() {
        return categorySlug;
    }

    public void setCategorySlug(String categorySlug) {
        this.categorySlug = categorySlug;
    }

    public int getEnrolledCount() {
        return enrolledCount;
    }

    public void setEnrolledCount(int enrolledCount) {
        this.enrolledCount = enrolledCount;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    public int getLessonCount() {
        return lessonCount;
    }

    public void setLessonCount(int lessonCount) {
        this.lessonCount = lessonCount;
    }

    public List<Section> getSections() {
        return sections;
    }

    public void setSections(List<Section> sections) {
        this.sections = sections == null ? new ArrayList<>() : sections;
    }

    /**
     * Fluent Builder for creating {@link Course} instances safely.
     */
    public static final class Builder {
        private long id;
        private long instructorId;
        private long categoryId;
        private String title;
        private String slug;
        private String subtitle;
        private String description;
        private String learningOutcomes = "";
        private CourseLevel level = CourseLevel.BEGINNER;
        private CourseStatus status = CourseStatus.DRAFT;
        private String thumbnailUrl = "/assets/images/courses/java-systems.svg";
        private int durationMinutes;
        private BigDecimal price = BigDecimal.ZERO;
        private int maxSeats = 500;
        private String language = "English";
        private Instant createdAt;
        private Instant updatedAt;
        private String instructorName;
        private String categoryName;

        public Builder id(long id) {
            this.id = id;
            return this;
        }

        public Builder instructorId(long instructorId) {
            this.instructorId = instructorId;
            return this;
        }

        public Builder categoryId(long categoryId) {
            this.categoryId = categoryId;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder slug(String slug) {
            this.slug = slug;
            return this;
        }

        public Builder subtitle(String subtitle) {
            this.subtitle = subtitle;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder learningOutcomes(String learningOutcomes) {
            this.learningOutcomes = learningOutcomes;
            return this;
        }

        public Builder level(CourseLevel level) {
            this.level = level;
            return this;
        }

        public Builder status(CourseStatus status) {
            this.status = status;
            return this;
        }

        public Builder thumbnailUrl(String thumbnailUrl) {
            this.thumbnailUrl = thumbnailUrl;
            return this;
        }

        public Builder durationMinutes(int durationMinutes) {
            this.durationMinutes = durationMinutes;
            return this;
        }

        public Builder price(BigDecimal price) {
            this.price = price == null ? BigDecimal.ZERO : price;
            return this;
        }

        public Builder maxSeats(int maxSeats) {
            this.maxSeats = maxSeats;
            return this;
        }

        public Builder language(String language) {
            this.language = language;
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(Instant updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public Builder instructorName(String instructorName) {
            this.instructorName = instructorName;
            return this;
        }

        public Builder categoryName(String categoryName) {
            this.categoryName = categoryName;
            return this;
        }

        public Course build() {
            return new Course(this);
        }
    }
}
