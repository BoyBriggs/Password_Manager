package com.lockness.storage;

import com.lockness.model.PasswordEntry;
import com.lockness.model.PasswordVault;
import com.lockness.security.CryptoMgr;
import org.json.JSONArray;
import org.json.JSONObject;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;

/**
 * Manages JSON file storage for password vault
 * Handles reading/writing encrypted passwords to JSON files
 */
public class JsonStorageManager {

    private static final String STORAGE_DIR = "vault_data";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /**
     * Save a user's vault to an encrypted JSON file
     */
    public static boolean saveVaultToJson(String username, PasswordVault vault, SecretKey masterKey) {
        try {
            // Create storage directory if it doesn't exist
            Path storageDir = Paths.get(STORAGE_DIR);
            if (!Files.exists(storageDir)) {
                Files.createDirectories(storageDir);
            }

            // Create JSON array for passwords
            JSONArray passwordsArray = new JSONArray();

            List<PasswordEntry> passwords = vault.getAllPasswords();
            for (PasswordEntry entry : passwords) {
                JSONObject entryObj = new JSONObject();
                entryObj.put("id", entry.getId());
                entryObj.put("website", entry.getWebsite());
                entryObj.put("username", entry.getUsername());
                entryObj.put("password", entry.getPassword()); // Already encrypted
                entryObj.put("created", entry.getCreatedDate().format(DATE_FORMATTER));
                entryObj.put("modified", entry.getLastModified().format(DATE_FORMATTER));

                passwordsArray.put(entryObj);
            }

            // Create main vault object
            JSONObject vaultObj = new JSONObject();
            vaultObj.put("owner", username);
            vaultObj.put("lastSaved", LocalDateTime.now().format(DATE_FORMATTER));
            vaultObj.put("passwords", passwordsArray);

            // Convert to string
            String jsonContent = vaultObj.toString(2); // Pretty print with indent 2

            // Encrypt the entire JSON content
            String encryptedContent = CryptoMgr.encryptToBase64(jsonContent, masterKey);

            // Save to file
            Path filePath = Paths.get(STORAGE_DIR, username + "_vault.json");
            Files.write(filePath, encryptedContent.getBytes());

            System.out.println("Vault saved successfully to: " + filePath.toAbsolutePath());
            return true;

        } catch (IOException e) {
            System.err.println("Error saving vault: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Load a user's vault from an encrypted JSON file
     */
    public static boolean loadVaultFromJson(String username, PasswordVault vault, SecretKey masterKey) {
        try {
            Path filePath = Paths.get(STORAGE_DIR, username + "_vault.json");

            // Check if file exists
            if (!Files.exists(filePath)) {
                System.out.println("No vault file found for user: " + username);
                return false;
            }

            // Read encrypted content
            String encryptedContent = new String(Files.readAllBytes(filePath));

            // Decrypt the content
            String jsonContent = CryptoMgr.decryptFromBase64(encryptedContent, masterKey);

            // Parse JSON
            JSONObject vaultObj = new JSONObject(jsonContent);
            JSONArray passwordsArray = vaultObj.getJSONArray("passwords");

            // Load passwords into vault
            for (int i = 0; i < passwordsArray.length(); i++) {
                JSONObject entryObj = passwordsArray.getJSONObject(i);

                String id = entryObj.getString("id");
                String website = entryObj.getString("website");
                String entryUsername = entryObj.getString("username");
                String encryptedPassword = entryObj.getString("password");

                // Create password entry (password is already encrypted)
                PasswordEntry entry = new PasswordEntry(
                        id,
                        website,
                        entryUsername,
                        encryptedPassword
                );

                // Restore timestamps if present
                if (entryObj.has("created")) {
                    LocalDateTime created = LocalDateTime.parse(
                            entryObj.getString("created"),
                            DATE_FORMATTER
                    );
                    // Note: Would need to add setter in PasswordEntry
                }

                // Add to vault (bypassing encryption since it's already encrypted)
                vault.addExistingEntry(entry);
            }

            System.out.println("Vault loaded successfully: " + passwordsArray.length() + " entries");
            return true;

        } catch (Exception e) {
            System.err.println("Error loading vault: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Delete a user's vault file
     */
    public static boolean deleteVaultFile(String username) {
        try {
            Path filePath = Paths.get(STORAGE_DIR, username + "_vault.json");

            if (Files.exists(filePath)) {
                Files.delete(filePath);
                System.out.println("Vault file deleted for user: " + username);
                return true;
            }

            return false;
        } catch (IOException e) {
            System.err.println("Error deleting vault file: " + e.getMessage());
            return false;
        }
    }

    /**
     * Check if a vault file exists for a user
     */
    public static boolean vaultFileExists(String username) {
        Path filePath = Paths.get(STORAGE_DIR, username + "_vault.json");
        return Files.exists(filePath);
    }

    /**
     * Import passwords from a plain JSON file (like your passwords.json)
     * Encrypts them during import
     */
    public static int importFromPlainJson(String jsonFilePath, PasswordVault vault) {
        try {
            Path filePath = Paths.get(jsonFilePath);

            if (!Files.exists(filePath)) {
                System.err.println("Import file not found: " + jsonFilePath);
                return 0;
            }

            String content = new String(Files.readAllBytes(filePath));
            JSONArray arr = new JSONArray(content);

            int imported = 0;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);

                String website = obj.getString("website");
                String password = obj.getString("password");

                // Use website as username if not provided
                String username = obj.optString("username", "");
                if (username.isEmpty()) {
                    username = "user@" + website;
                }

                // Add to vault (will be encrypted automatically)
                vault.addPassword(website, username, password);
                imported++;
            }

            System.out.println("Imported " + imported + " passwords");
            return imported;

        } catch (Exception e) {
            System.err.println("Error importing passwords: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }
}