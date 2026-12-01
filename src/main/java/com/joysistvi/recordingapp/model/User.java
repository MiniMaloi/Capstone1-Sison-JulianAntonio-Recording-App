
package com.joysistvi.recordingapp.model;

import java.sql.Timestamp;

public class User {

    private int id;
    private String username;
    private String passwordHash;
    private String email;
    private String role;
    private Timestamp createdAt;
    private boolean archived;

    public User() {
    }

    public User(
            String username,
            String passwordHash,
            String email) {

        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.role = "USER";
    }

    public User(
            int id,
            String username,
            String passwordHash,
            String email,
            String role,
            Timestamp createdAt,
            boolean archived) {

        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.role = role;
        this.createdAt = createdAt;
        this.archived = archived;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }
}
