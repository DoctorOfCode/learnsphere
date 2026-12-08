package com.learnsphere.dao;

import java.time.LocalDate;
import java.util.Map;

/**
 * Persistence contract for daily learner study logs powering streak and time charts.
 */
public interface StudyLogDAO {

    void addStudyMinutes(long userId, long courseId, LocalDate date, int minutes);

    Map<LocalDate, Integer> findDailyMinutes(long userId, int days);
}
