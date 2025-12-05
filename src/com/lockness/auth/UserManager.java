package com.lockness.auth;

import com.lockness.storage.UserStorageManager;
import java.util.HashMap;

public class UserManager {

    private static HashMap<String, User> users = new HashMap<>();
    private User currentUser = null;
    private static boolean loadedFromFile = false;

    /**
     * Constructor - loads users from file on first use
     */
    public UserManager() {
        if (!loadedFromFile) {
            users = UserStorageManager.loadUsers();
            loadedFromFile = true;
        }
    }

    public static boolean registerUser(String username, String password) {
        // Check if username already exists
        if (users.containsKey(username)) {
            System.out.println("Registration failed: username already exists.");
            return false;
        }

        // Create the new user
        users.put(username, new User(username, password));

        // Save users to file
        UserStorageManager.saveUsers(users);

        return true;
    }

    public boolean login(String username, String password) {
        // Prevent login while someone is already logged in
        if (currentUser != null) {
            System.out.println("Login failed: A user is already logged in (" +
                    currentUser.getUsername() + ").");
            return false;
        }

        // Check if username exists
        if (!users.containsKey(username)) {
            return false;
        }

        User user = users.get(username);

        // Validate password
        if (user.checkPassword(password)) {
            currentUser = user;  // Mark user as logged in
            return true;
        }

        return false;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean resetPassword(String username, String currentPassword, String newPassword) {
        if (!users.containsKey(username)) {
            return false;
        }

        try {
            users.get(username).resetPassword(currentPassword, newPassword);
            UserStorageManager.saveUsers(users);
            return true;
        } catch (IllegalArgumentException e) {
            return false; // wrong current password
        }
    }

    public User getUser(String username) {
        return users.get(username);
    }

    public User getCurrentUser() {
        return currentUser;
    }
}