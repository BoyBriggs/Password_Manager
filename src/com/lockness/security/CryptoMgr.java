package com.lockness.security;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Cryptography Manager for LockNess Password Vault
 * Handles all encryption, decryption, and password hashing operations
 */
public class CryptoMgr {

    // SecureRandom = Java's safe random number generator
    private static final SecureRandom secureRandom = new SecureRandom();

    // AES/GCM uses a 128-bit authentication tag. This is standard.
    private static final int GCM_TAG_LENGTH = 128;

    // =========================================================
    // 1. GENERATING SALT (RANDOM BYTES)
    // =========================================================
    /**
     * A salt is random data mixed into a password before hashing.
     * It ensures that even if two users have the same password,
     * the hashes will not match. This protects against rainbow table attacks.
     */
    public static byte[] generateSalt(int length) {
        byte[] salt = new byte[length];   // create empty byte array
        secureRandom.nextBytes(salt);     // fill with random values
        return salt;
    }

    // =========================================================
    // 2. HASHING THE MASTER PASSWORD USING SHA-256
    // =========================================================
    /**
     * Hashes the user's master password using SHA-256 and a salt.
     * This hash is what you store in the database (NOT the real password).
     */
    public static String hashPassword(String password, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            // Mix the salt into the password before hashing
            md.update(salt);

            // Hash the password -> returns bytes
            byte[] digest = md.digest(password.getBytes());

            // Convert bytes to a readable string (Base64)
            return Base64.getEncoder().encodeToString(digest);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    /**
     * Verifies if a user's login password is correct.
     * It simply re-hashes the input password with the stored salt
     * and checks if the hashes match.
     */
    public static boolean verifyPassword(String rawPassword,
                                         String storedHash,
                                         byte[] salt) {
        String newHash = hashPassword(rawPassword, salt);
        return constantTimeEquals(storedHash, newHash);
    }

    /**
     * Prevents timing attacks by ensuring the comparison takes
     * the same amount of time regardless of how similar the strings are.
     */
    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) return false;

        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }

    // =========================================================
    // 3. DERIVING A KEY FOR VAULT ENCRYPTION (PBKDF2)
    // =========================================================
    /**
     * Converts the user's master password into a strong AES key.
     * This key is what encrypts and decrypts all stored passwords.
     *
     * PBKDF2 = Password-Based Key Derivation Function 2
     * - makes brute force way harder
     * - uses salt + lots of iterations
     */
    public static SecretKey deriveKeyFromPassword(String password, byte[] salt) {
        try {
            int iterations = 65536; // makes cracking harder
            int keyLength = 256;    // AES-256

            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(), // user password
                    salt,                   // random salt
                    iterations,             // difficulty
                    keyLength               // key size
            );

            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            // Generate the raw key bytes
            byte[] keyBytes = skf.generateSecret(spec).getEncoded();

            // Convert to an AES key object
            return new SecretKeySpec(keyBytes, "AES");

        } catch (Exception e) {
            throw new RuntimeException("Error deriving key", e);
        }
    }

    // =========================================================
    // 4. ENCRYPTING VAULT PASSWORDS (AES/GCM)
    // =========================================================
    /**
     * Encrypts a plaintext password using AES/GCM mode.
     *
     * Steps:
     * 1. Generate a random IV (initialization vector) – required for AES/GCM.
     * 2. Use AES to turn plaintext -> ciphertext.
     * 3. Encode IV + ciphertext into a single Base64 string for storage.
     */
    public static String encryptToBase64(String plaintext, SecretKey key) {
        try {
            // Create a 96-bit IV (recommended size for AES/GCM)
            byte[] iv = new byte[12];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

            // GCM parameter holds IV + tag length
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);

            // Initialize cipher in ENCRYPT mode
            cipher.init(Cipher.ENCRYPT_MODE, key, spec);

            // Encrypt plaintext -> ciphertext bytes
            byte[] cipherText = cipher.doFinal(plaintext.getBytes());

            // Convert IV and ciphertext to Base64 for easy storage
            String ivB64 = Base64.getEncoder().encodeToString(iv);
            String ctB64 = Base64.getEncoder().encodeToString(cipherText);

            // Return format: "IV:CIPHERTEXT"
            return ivB64 + ":" + ctB64;

        } catch (Exception e) {
            throw new RuntimeException("Encryption error", e);
        }
    }

    // =========================================================
    // 5. DECRYPTING VAULT PASSWORDS (AES/GCM)
    // =========================================================
    /**
     * Reverses what encryptToBase64() does.
     *
     * 1. Split the "IV:ciphertext" format.
     * 2. Decode Base64 back into bytes.
     * 3. Use AES/GCM decrypt mode.
     */
    public static String decryptFromBase64(String combined, SecretKey key) {
        try {
            // Split stored "iv:ciphertext"
            String[] parts = combined.split(":");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid encrypted format");
            }

            byte[] iv = Base64.getDecoder().decode(parts[0]);
            byte[] cipherText = Base64.getDecoder().decode(parts[1]);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

            // Same IV is required to decrypt
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);

            // Initialize cipher in DECRYPT mode
            cipher.init(Cipher.DECRYPT_MODE, key, spec);

            // Decrypt bytes -> original password text
            byte[] plainBytes = cipher.doFinal(cipherText);

            return new String(plainBytes);

        } catch (Exception e) {
            throw new RuntimeException("Decryption error", e);
        }
    }
}