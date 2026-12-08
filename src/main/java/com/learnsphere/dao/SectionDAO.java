package com.learnsphere.dao;

import com.learnsphere.model.Section;
import java.util.List;

/**
 * Persistence contract for course curriculum {@link Section} records.
 */
public interface SectionDAO extends Repository<Section, Long> {

    List<Section> findByCourseId(long courseId);

    int nextSortOrder(long courseId);
}
