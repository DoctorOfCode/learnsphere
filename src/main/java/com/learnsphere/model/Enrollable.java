package com.learnsphere.model;

/**
 * Contract for learning offerings that support student enrollment and seat limits.
 */
public interface Enrollable {

    long getId();

    int getMaxSeats();

    boolean isPublished();
}
