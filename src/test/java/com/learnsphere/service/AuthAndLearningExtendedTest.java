package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.learnsphere.config.AppConfig;
import com.learnsphere.dao.TokenDAO;
import com.learnsphere.dao.UserDAO;
import com.learnsphere.exception.ValidationException;
import com.learnsphere.model.PasswordResetToken;
import com.learnsphere.model.RememberMeToken;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.Student;
import com.learnsphere.model.User;
import com.learnsphere.util.PasswordUtil;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthAndLearningExtendedTest {

    @Mock private UserDAO userDAO;
    @Mock private TokenDAO tokenDAO;
    @Mock private NotificationDispatcher dispatcher;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userDAO, tokenDAO, dispatcher, new AppConfig());
    }

    @Test
    void coversProfileUpdatesPasswordChangeResetInitiationAndAdminOps() {
        Student s = new Student();
        s.setId(6L);
        s.setFullName("Alex");
        s.setEmail("alex@learnsphere.dev");
        s.setPasswordHash(PasswordUtil.hashPassword("OldPass123", 4));

        when(userDAO.findByEmail("alex@learnsphere.dev")).thenReturn(Optional.of(s));
        Optional<String> rawReset = authService.initiatePasswordReset("alex@learnsphere.dev");
        assertTrue(rawReset.isPresent());
        verify(tokenDAO).savePasswordResetToken(any(PasswordResetToken.class));

        String rmToken = authService.issueRememberMeToken(6L);
        assertTrue(rmToken.contains(":"));
        verify(tokenDAO).saveRememberMeToken(any(RememberMeToken.class));
        authService.revokeRememberMe(rmToken);
        verify(tokenDAO).deleteRememberMeBySelector(rmToken.split(":")[0]);

        when(userDAO.findById(6L)).thenReturn(Optional.of(s));
        User updated = authService.updateProfile(6L, "Alex Updated", "Senior Learner", "Bio");
        assertNotNull(updated);
        verify(userDAO).updateProfile(6L, "Alex Updated", "Senior Learner", "Bio");

        assertThrows(ValidationException.class, () -> authService.changePassword(6L, "WrongOld1", "NewPass123"));
        authService.changePassword(6L, "OldPass123", "NewPass123");
        verify(userDAO).updatePasswordHash(eq(6L), anyString());

        when(userDAO.findAll()).thenReturn(List.of(s));
        assertEquals(1, authService.listAllUsers().size());
        authService.setUserActive(6L, false);
        verify(userDAO).updateActiveStatus(6L, false);
        authService.setUserRole(6L, RoleType.INSTRUCTOR);
        verify(userDAO).updateUserRole(6L, RoleType.INSTRUCTOR);
    }
}
