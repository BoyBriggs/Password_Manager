package com.lockness.auth;

import com.lockness.security.CryptoMgr;

import javax.crypto.SecretKey;
import java.io.Serializable;
import java.util.Base64;

/**
 * User model with enhanced security using salt-based password hashing
 * and encryption key derivation from master password
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private String username;
    private String passwordHash;
    private byte[] salt;  // Salt for password hashing
    private transient SecretKey encryptionKey;  // Derived from master password (not serialized)

    public User(String username, String password) {
        this.username = username;

        // Generate a random salt for this user
        this.salt = CryptoMgr.generateSalt(16);

        // Hash the password with the salt
        this.passwordHash = CryptoMgr.hashPassword(password, salt);

        // Derive the encryption key from the password
        this.encryptionKey = CryptoMgr.deriveKeyFromPassword(password, salt);
    }

    public String getUsername() {
        return username;
    }

    /**
     * Get password hash (for persistence)
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Check if the provided password is correct
     */
    public boolean checkPassword(String password) {
        boolean isValid = CryptoMgr.verifyPassword(password, passwordHash, salt);

        // If password is valid, derive the encryption key
        if (isValid && encryptionKey == null) {
            encryptionKey = CryptoMgr.deriveKeyFromPassword(password, salt);
        }

        return isValid;
    }

    /**
     * Get the encryption key for this user's vault
     * This key is used to encrypt/decrypt stored passwords
     */
    public SecretKey getEncryptionKey() {
        return encryptionKey;
    }

    /**
     * Reset user's password (requires current password for verification)
     */
    public void resetPassword(String currentPassword, String newPassword) {
        if (!checkPassword(currentPassword)) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        // Generate new salt
        this.salt = CryptoMgr.generateSalt(16);

        // Hash new password
        this.passwordHash = CryptoMgr.hashPassword(newPassword, salt);

        // Derive new encryption key
        this.encryptionKey = CryptoMgr.deriveKeyFromPassword(newPassword, salt);
    }

    /**
     * Get the salt (for persistence/serialization)
     */
    public String getSaltAsBase64() {
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Create user from stored data (for loading from file)
     */
    public static User fromStoredData(String username, String passwordHash, byte[] salt) {
        User user = new User();
        user.username = username;
        user.passwordHash = passwordHash;
        user.salt = salt;
        // Note: encryptionKey will be derived on login
        return user;
    }

    /**
     * Private constructor for fromStoredData
     */
    private User() {
    }
}