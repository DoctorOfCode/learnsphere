package com.learnsphere.model;

import java.util.Collections;
import java.util.List;

/**
 * Generic pagination container supporting catalog browsing and administrative tables.
 *
 * @param <T> element type held by the page
 */
public class Page<T> {

    private final List<T> content;
    private final int pageNumber;
    private final int pageSize;
    private final long totalElements;
    private final int totalPages;

    public Page(List<T> content, int pageNumber, int pageSize, long totalElements) {
        this.content = content == null ? Collections.emptyList() : Collections.unmodifiableList(content);
        this.pageNumber = Math.max(1, pageNumber);
        this.pageSize = Math.max(1, pageSize);
        this.totalElements = Math.max(0L, totalElements);
        this.totalPages = (int) Math.ceil((double) this.totalElements / this.pageSize);
    }

    public List<T> getContent() {
        return content;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isHasNext() {
        return pageNumber < totalPages;
    }

    public boolean isHasPrevious() {
        return pageNumber > 1;
    }

    public boolean isEmpty() {
        return content.isEmpty();
    }
}
