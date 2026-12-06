package com.trackit.controller;

import com.trackit.dao.UserDAO;
import com.trackit.exception.ValidationException;
import com.trackit.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AuthenticationController Registration, Login & Password Update Tests")
class AuthenticationControllerTest {

    private static final String TEST_USER = "auth_unit_user";
    private AuthenticationController authController;
    private UserDAO userDAO;

    @BeforeEach
    void setUp() {
        userDAO = new UserDAO();
        userDAO.deleteUser(TEST_USER);
        authController = new AuthenticationController();
    }

    @AfterEach
    void tearDown() {
        userDAO.deleteUser(TEST_USER);
    }

    @Test
    @DisplayName("Should register valid user and authenticate with matching password")
    void testRegisterAndAuthenticateUser() {
        boolean created = authController.registerUser(TEST_USER, "Secret123", "test@trackit.local");
        assertTrue(created);
        assertTrue(authController.userExists(TEST_USER));

        User fetched = authController.getUser(TEST_USER);
        assertNotNull(fetched);
        assertEquals("test@trackit.local", fetched.getEmail());

        assertTrue(authController.authenticateUser(TEST_USER, "Secret123"));
        assertFalse(authController.authenticateUser(TEST_USER, "WrongPass"));
        assertFalse(authController.authenticateUser("unknown_nonexistent_user", "Secret123"));
    }

    @Test
    @DisplayName("Should reject duplicate registration and invalid registration inputs with ValidationException")
    void testRegistrationValidationAndDuplicateRejection() {
        assertThrows(ValidationException.class,
                () -> authController.registerUser("", "Secret123", "a@b.com"));
        assertThrows(ValidationException.class,
                () -> authController.registerUser(TEST_USER, "123", "a@b.com"));
        assertThrows(ValidationException.class,
                () -> authController.registerUser(TEST_USER, "Secret123", " "));

        assertTrue(authController.registerUser(TEST_USER, "Secret123", "a@b.com"));
        assertFalse(authController.registerUser(TEST_USER, "OtherPass1", "other@b.com"));
    }

    @Test
    @DisplayName("Should update password when old password is verified and reject invalid old password")
    void testChangePassword() {
        authController.registerUser(TEST_USER, "OldPass123", "user@trackit.local");

        assertFalse(authController.changePassword(TEST_USER, "WrongOldPass", "NewPass456"));
        assertTrue(authController.authenticateUser(TEST_USER, "OldPass123"));

        assertTrue(authController.changePassword(TEST_USER, "OldPass123", "NewPass456"));
        assertFalse(authController.authenticateUser(TEST_USER, "OldPass123"));
        assertTrue(authController.authenticateUser(TEST_USER, "NewPass456"));
    }
}
