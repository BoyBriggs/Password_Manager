package com.lockness.utils;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PasswordGenerator {

    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "!@#$%^&*()-_=+[]{}|;:,.<>?/";

    private static final SecureRandom random = new SecureRandom();

    /**
     * Generates a password using selected criteria.
     */
    public static String generate(
            int length,
            boolean includeLower,
            boolean includeUpper,
            boolean includeDigits,
            boolean includeSpecial
    ) {
        StringBuilder pool = new StringBuilder();
        List<Character> password = new ArrayList<>();

        if (includeLower) {
            addRandomChar(password, LOWER);
            pool.append(LOWER);
        }
        if (includeUpper) {
            addRandomChar(password, UPPER);
            pool.append(UPPER);
        }
        if (includeDigits) {
            addRandomChar(password, DIGITS);
            pool.append(DIGITS);
        }
        if (includeSpecial) {
            addRandomChar(password, SPECIAL);
            pool.append(SPECIAL);
        }

        if (pool.length() == 0)
            throw new IllegalArgumentException("No character types selected.");

        // Fill rest of password length
        while (password.size() < length) {
            password.add(pool.charAt(random.nextInt(pool.length())));
        }

        // Shuffle for randomness
        Collections.shuffle(password);

        // Convert to String
        StringBuilder result = new StringBuilder();
        for (char c : password) result.append(c);

        return result.toString();
    }

    private static void addRandomChar(List<Character> list, String fromSet) {
        list.add(fromSet.charAt(random.nextInt(fromSet.length())));
    }
}
