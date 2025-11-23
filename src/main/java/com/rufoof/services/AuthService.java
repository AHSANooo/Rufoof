package com.rufoof.services;

import com.rufoof.dao.UserDAO;
import com.rufoof.models.User;

public class AuthService {

    private final UserDAO userDAO;
    private static User currentUser = null;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    // Login user
    public User login(String username, String password) {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            return null;
        }

        User user = userDAO.authenticate(username, password);

        if (user != null) {
            // Check if user account is active
            if (user.getStatus() == User.UserStatus.ACTIVE) {
                currentUser = user;
                return user;
            } else if (user.getStatus() == User.UserStatus.PENDING) {
                System.out.println("Account is pending approval");
                return null;
            } else if (user.getStatus() == User.UserStatus.SUSPENDED) {
                System.out.println("Account is suspended");
                return null;
            } else if (user.getStatus() == User.UserStatus.BANNED) {
                System.out.println("Account is banned");
                return null;
            }
        }

        return null;
    }

    // Register new user - UPDATED (no userType parameter)
    public boolean register(String username, String password, String email, String fullName,
                            String contactInfo, String address) {

        // Validate inputs
        if (username == null || username.isEmpty() ||
                password == null || password.isEmpty() ||
                email == null || email.isEmpty() ||
                fullName == null || fullName.isEmpty()) {
            return false;
        }

        // Check if username already exists
        if (userDAO.getUserByUsername(username) != null) {
            System.out.println("Username already exists");
            return false;
        }

        // Create new user - Always REGULAR type
        User newUser = new User(username, password, email, fullName);
        newUser.setContactInfo(contactInfo);
        newUser.setAddress(address);
        newUser.setUserType(User.UserType.REGULAR);  // Always REGULAR
        newUser.setStatus(User.UserStatus.PENDING);  // Requires admin approval

        return userDAO.createUser(newUser);
    }

    // Logout
    public void logout() {
        currentUser = null;
    }

    // Get current logged-in user
    public static User getCurrentUser() {
        return currentUser;
    }

    // Check if user is logged in
    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    // Check if current user is admin
    public static boolean isAdmin() {
        return currentUser != null && currentUser.getUserType() == User.UserType.ADMIN;
    }

    // Check if current user is regular user
    public static boolean isRegularUser() {
        return currentUser != null && currentUser.getUserType() == User.UserType.REGULAR;
    }
}