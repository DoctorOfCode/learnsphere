package com.learnsphere.dao;

import static org.junit.jupiter.api.Assertions.*;

import com.learnsphere.dao.impl.JdbcUserDAO;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.Student;
import com.learnsphere.model.User;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcUserDAOTest {

    private UserDAO userDAO;

    @BeforeEach
    void setUp() throws Exception {
        H2DatabaseSupport.initSchemaAndSeed();
        userDAO = new JdbcUserDAO();
    }

    @Test
    void savesFindsAndUpdatesUser() {
        Student s = new Student();
        s.setFullName("Maya Patel");
        s.setEmail("maya@learnsphere.dev");
        s.setPasswordHash("$2a$10$hash");
        s.setHeadline("Backend Learner");
        User saved = userDAO.save(s);

        assertTrue(saved.getId() > 0);
        Optional<User> fetched = userDAO.findByEmail("MAYA@learnsphere.dev");
        assertTrue(fetched.isPresent());
        assertEquals(RoleType.STUDENT, fetched.get().getRoleType());

        userDAO.updateStreak(saved.getId(), 5, 10, LocalDate.now());
        User reloaded = userDAO.findById(saved.getId()).orElseThrow();
        assertEquals(5, reloaded.getCurrentStreak());
        assertEquals(10, reloaded.getLongestStreak());
        assertEquals(2L, userDAO.countByRole(RoleType.STUDENT));
    }
}
