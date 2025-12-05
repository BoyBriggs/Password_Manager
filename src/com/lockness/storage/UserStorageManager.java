package com.lockness.storage;

import com.lockness.auth.User;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.HashMap;

/**
 * Manages persistent storage of user accounts
 */
public class UserStorageManager {

    private static final String STORAGE_DIR = "vault_data";
    private static final String USERS_FILE = "users.json";

    /**
     * Save all users to JSON file
     */
    public static boolean saveUsers(HashMap<String, User> users) {
        try {
            // Create storage directory if it doesn't exist
            Path storageDir = Paths.get(STORAGE_DIR);
            if (!Files.exists(storageDir)) {
                Files.createDirectories(storageDir);
            }

            // Create JSON array for users
            JSONArray usersArray = new JSONArray();

            for (User user : users.values()) {
                JSONObject userObj = new JSONObject();
                userObj.put("username", user.getUsername());
                userObj.put("passwordHash", user.getPasswordHash());
                userObj.put("salt", user.getSaltAsBase64());

                usersArray.put(userObj);
            }

            // Save to file
            Path filePath = Paths.get(STORAGE_DIR, USERS_FILE);
            String jsonContent = usersArray.toString(2); // Pretty print
            Files.write(filePath, jsonContent.getBytes());

            System.out.println("Users saved successfully: " + users.size() + " users");
            return true;

        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Load all users from JSON file
     */
    public static HashMap<String, User> loadUsers() {
        HashMap<String, User> users = new HashMap<>();

        try {
            Path filePath = Paths.get(STORAGE_DIR, USERS_FILE);

            // Check if file exists
            if (!Files.exists(filePath)) {
                System.out.println("No users file found. Starting fresh.");
                return users;
            }

            // Read and parse JSON
            String content = new String(Files.readAllBytes(filePath));
            JSONArray usersArray = new JSONArray(content);

            for (int i = 0; i < usersArray.length(); i++) {
                JSONObject userObj = usersArray.getJSONObject(i);

                String username = userObj.getString("username");
                String passwordHash = userObj.getString("passwordHash");
                String saltBase64 = userObj.getString("salt");

                // Decode salt
                byte[] salt = Base64.getDecoder().decode(saltBase64);

                // Create user with existing hash and salt
                User user = User.fromStoredData(username, passwordHash, salt);
                users.put(username, user);
            }

            System.out.println("Users loaded successfully: " + users.size() + " users");

        } catch (Exception e) {
            System.err.println("Error loading users: " + e.getMessage());
            e.printStackTrace();
        }

        return users;
    }

    /**
     * Check if users file exists
     */
    public static boolean usersFileExists() {
        Path filePath = Paths.get(STORAGE_DIR, USERS_FILE);
        return Files.exists(filePath);
    }
}