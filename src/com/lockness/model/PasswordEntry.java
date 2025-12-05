package com.lockness.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a stored password entry in the vault
 */
public class PasswordEntry implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String website;
    private String username;
    private String password;
    private LocalDateTime createdDate;
    private LocalDateTime lastModified;

    public PasswordEntry(String id, String website, String username, String password) {
        this.id = id;
        this.website = website;
        this.username = username;
        this.password = password;
        this.createdDate = LocalDateTime.now();
        this.lastModified = LocalDateTime.now();
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getWebsite() {
        return website;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    // Setters
    public void setWebsite(String website) {
        this.website = website;
        this.lastModified = LocalDateTime.now();
    }

    public void setUsername(String username) {
        this.username = username;
        this.lastModified = LocalDateTime.now();
    }

    public void setPassword(String password) {
        this.password = password;
        this.lastModified = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return website + " (" + username + ")";
    }
}