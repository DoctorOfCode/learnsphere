package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.learnsphere.config.AppConfig;
import com.learnsphere.dao.TokenDAO;
import com.learnsphere.dao.UserDAO;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.exception.ValidationException;
import com.learnsphere.model.Notification;
import com.learnsphere.model.PasswordResetToken;
import com.learnsphere.model.RememberMeToken;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.Student;
import com.learnsphere.model.User;
import com.learnsphere.util.PasswordUtil;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserDAO userDAO;
    @Mock private TokenDAO tokenDAO;
    @Mock private NotificationDispatcher dispatcher;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userDAO, tokenDAO, dispatcher, new AppConfig());
    }

    @Test
    void registersStudentAndRejectsAdminEscalation() {
        when(userDAO.findByEmail("new@learnsphere.dev")).thenReturn(Optional.empty());
        when(userDAO.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(42L);
            return u;
        });

        User created = authService.register("New User", "new@learnsphere.dev", "StrongPass1", RoleType.ADMIN);
        assertEquals(RoleType.STUDENT, created.getRoleType());
        assertEquals(42L, created.getId());
        verify(dispatcher).publish(any(Notification.class));
    }

    @Test
    void rejectsDuplicateEmailOnRegistration() {
        when(userDAO.findByEmail("dup@learnsphere.dev")).thenReturn(Optional.of(new Student()));
        assertThrows(ValidationException.class,
                () -> authService.register("Dup", "dup@learnsphere.dev", "StrongPass1", RoleType.STUDENT));
    }

    @Test
    void authenticatesValidUserAndBlocksWrongPasswordOrInactiveUser() {
        Student student = new Student();
        student.setId(1L);
        student.setEmail("alex@learnsphere.dev");
        student.setPasswordHash(PasswordUtil.hashPassword("Secret123", 4));
        student.setActive(true);

        when(userDAO.findByEmail("alex@learnsphere.dev")).thenReturn(Optional.of(student));

        User ok = authService.authenticate("alex@learnsphere.dev", "Secret123");
        assertEquals(1L, ok.getId());

        assertThrows(AuthenticationException.class,
                () -> authService.authenticate("alex@learnsphere.dev", "Wrong123"));

        student.setActive(false);
        assertThrows(AuthenticationException.class,
                () -> authService.authenticate("alex@learnsphere.dev", "Secret123"));
    }

    @Test
    void rotatesRememberMeAndCompletesPasswordReset() {
        Student student = new Student();
        student.setId(7L);
        student.setActive(true);

        RememberMeToken rm = new RememberMeToken();
        rm.setUserId(7L);
        rm.setSelector("sel1");
        rm.setValidatorHash(PasswordUtil.sha256Hex("val1"));
        rm.setExpiresAt(Instant.now().plusSeconds(600));

        when(tokenDAO.findValidRememberMeToken("sel1")).thenReturn(Optional.of(rm));
        when(userDAO.findById(7L)).thenReturn(Optional.of(student));

        assertTrue(authService.authenticateWithRememberMe("sel1:val1").isPresent());
        verify(tokenDAO).deleteRememberMeBySelector("sel1");

        PasswordResetToken reset = new PasswordResetToken();
        reset.setId(9L);
        reset.setUserId(7L);
        reset.setTokenHash(PasswordUtil.sha256Hex("rawToken"));
        reset.setExpiresAt(Instant.now().plusSeconds(600));
        when(tokenDAO.findValidPasswordResetToken(PasswordUtil.sha256Hex("rawToken"))).thenReturn(Optional.of(reset));

        authService.completePasswordReset("rawToken", "NewStrong99");
        verify(userDAO).updatePasswordHash(eq(7L), anyString());
        verify(tokenDAO).markPasswordResetUsed(9L);
    }
}
