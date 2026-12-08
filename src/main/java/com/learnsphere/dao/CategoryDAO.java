package com.learnsphere.dao;

import com.learnsphere.model.Category;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for {@link Category} taxonomy queries.
 */
public interface CategoryDAO extends Repository<Category, Long> {

    Optional<Category> findBySlug(String slug);

    List<Category> findAllWithCourseCounts();
}
