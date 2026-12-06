package com.trackit.controller;

import com.trackit.dao.UserDAO;
import com.trackit.exception.TrackitException;
import com.trackit.exception.ValidationException;
import com.trackit.model.User;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

/**
 * Handles user authentication and registration validation.
 */
public class AuthenticationController {
    private final UserDAO userDAO;
    
    public AuthenticationController() {
        this(new UserDAO());
    }

    /**
     * Dependency-injection constructor supporting DAO substitution (DIP).
     */
    public AuthenticationController(UserDAO userDAO) {
        this.userDAO = Objects.requireNonNull(userDAO, "userDAO must not be null");
    }
    
    /**
     * Register a new user
     */
    public boolean registerUser(String username, String password, String email) {
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("Username cannot be empty");
        }
        if (password == null || password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email cannot be empty");
        }
        
        String passwordHash = hashPassword(password);
        User user = new User(username, passwordHash, email);
        return userDAO.createUser(user);
    }
    
    /**
     * Authenticate user with username and password
     */
    public boolean authenticateUser(String username, String password) {
        User user = userDAO.getUser(username);
        if (user == null) {
            return false;
        }
        return user.getPasswordHash().equals(hashPassword(password));
    }
    
    /**
     * Get user information
     */
    public User getUser(String username) {
        return userDAO.getUser(username);
    }
    
    /**
     * Check if username exists
     */
    public boolean userExists(String username) {
        return userDAO.userExists(username);
    }
    
    /**
     * Hash password using SHA-256
     */
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new TrackitException("Error hashing password", e);
        }
    }
    
    /**
     * Change user password
     */
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        if (! authenticateUser(username, oldPassword)) {
            return false;
        }
        
        User user = userDAO.getUser(username);
        if (user == null) {
            return false;
        }
        
        user.setPasswordHash(hashPassword(newPassword));
        userDAO.updateUser(user);
        return true;
    }
}