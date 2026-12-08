package com.learnsphere.dao;

import java.util.List;
import java.util.Optional;

/**
 * Generic persistence contract for domain aggregates.
 *
 * @param <T> entity type
 * @param <ID> primary key type
 */
public interface Repository<T, ID> {

    Optional<T> findById(ID id);

    List<T> findAll();

    T save(T entity);

    void update(T entity);

    boolean deleteById(ID id);
}
