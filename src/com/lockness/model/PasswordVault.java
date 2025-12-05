package com.lockness.model;

import com.lockness.security.CryptoMgr;
import javax.crypto.SecretKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * Manages encrypted password storage for each user
 * Passwords are encrypted using AES-256/GCM before storage
 */
public class PasswordVault {

    private static HashMap<String, PasswordVault> userVaults = new HashMap<>();
    private HashMap<String, PasswordEntry> passwords;
    private String ownerUsername;
    private SecretKey encryptionKey;  // AES key for encrypting passwords

    private PasswordVault(String ownerUsername) {
        this.ownerUsername = ownerUsername;
        this.passwords = new HashMap<>();
    }

    /**
     * Get or create a vault for a specific user
     */
    public static PasswordVault getVault(String username) {
        if (!userVaults.containsKey(username)) {
            userVaults.put(username, new PasswordVault(username));
        }
        return userVaults.get(username);
    }

    /**
     * Set the encryption key for this vault
     * Must be called after user login to enable encryption
     */
    public void setEncryptionKey(SecretKey key) {
        this.encryptionKey = key;
    }

    /**
     * Add a new password entry (encrypts password before storage)
     */
    public PasswordEntry addPassword(String website, String username, String password) {
        if (encryptionKey == null) {
            throw new IllegalStateException("Encryption key not set. User must be logged in.");
        }

        String id = UUID.randomUUID().toString();

        // Encrypt the password before storing
        String encryptedPassword = CryptoMgr.encryptToBase64(password, encryptionKey);

        PasswordEntry entry = new PasswordEntry(id, website, username, encryptedPassword);
        passwords.put(id, entry);
        return entry;
    }

    /**
     * Update an existing password entry (encrypts new password)
     */
    public boolean updatePassword(String id, String newPassword) {
        if (encryptionKey == null) {
            throw new IllegalStateException("Encryption key not set. User must be logged in.");
        }

        if (passwords.containsKey(id)) {
            // Encrypt the new password
            String encryptedPassword = CryptoMgr.encryptToBase64(newPassword, encryptionKey);
            passwords.get(id).setPassword(encryptedPassword);
            return true;
        }
        return false;
    }

    /**
     * Delete a password entry
     */
    public boolean deletePassword(String id) {
        return passwords.remove(id) != null;
    }

    /**
     * Get a specific password entry
     */
    public PasswordEntry getPassword(String id) {
        return passwords.get(id);
    }

    /**
     * Get decrypted password for a specific entry
     */
    public String getDecryptedPassword(String id) {
        if (encryptionKey == null) {
            throw new IllegalStateException("Encryption key not set. User must be logged in.");
        }

        PasswordEntry entry = passwords.get(id);
        if (entry == null) {
            return null;
        }

        // Decrypt the password
        return CryptoMgr.decryptFromBase64(entry.getPassword(), encryptionKey);
    }

    /**
     * Get all password entries (passwords remain encrypted)
     */
    public List<PasswordEntry> getAllPasswords() {
        return new ArrayList<>(passwords.values());
    }

    /**
     * Check if vault is empty
     */
    public boolean isEmpty() {
        return passwords.isEmpty();
    }

    /**
     * Get number of stored passwords
     */
    public int getPasswordCount() {
        return passwords.size();
    }

    /**
     * Add an existing password entry (for loading from storage)
     * Password should already be encrypted
     */
    public void addExistingEntry(PasswordEntry entry) {
        passwords.put(entry.getId(), entry);
    }

    /**
     * Clear the vault (useful for logout)
     */
    public void clear() {
        this.encryptionKey = null;
    }
}