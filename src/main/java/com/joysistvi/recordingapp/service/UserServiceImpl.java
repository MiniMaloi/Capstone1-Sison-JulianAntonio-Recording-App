
package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.repository.UserRepository;

import org.mindrot.jbcrypt.BCrypt;

import java.util.Collections;
import java.util.List;

public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Retrieve active users
    @Override
    public List<User> getAllActiveUsers() {
        return userRepository.findAllActive();
    }

    // Retrieve archived users
    @Override
    public List<User> getAllArchivedUsers() {
        return userRepository.findAllArchived();
    }

    // Retrieve user by ID
    @Override
    public User getUserById(int id) {

        if (id <= 0) {
            return null;
        }

        return userRepository.findById(id);
    }

    // Register a new user
    @Override
    public boolean createUser(
            String username,
            String password,
            String email) {

        // Validate username
        if (!isValidUsername(username)) {
            return false;
        }

        // Validate password
        if (password == null
                || password.trim().isEmpty()
                || password.length() < 6) {
            return false;
        }

        // Validate email
        if (!isValidEmail(email)) {
            return false;
        }

        String cleanUsername = username.trim();
        String cleanEmail = email.trim();

        // Check duplicate username
        if (userRepository.findByUsername(cleanUsername) != null) {
            return false;
        }

        // Check duplicate email
        if (userRepository.findByEmail(cleanEmail) != null) {
            return false;
        }

        // Hash password using BCrypt
        String hashedPassword =
                BCrypt.hashpw(password, BCrypt.gensalt());

        // Create User object
        User user = new User(
                cleanUsername,
                hashedPassword,
                cleanEmail
        );

        return userRepository.save(user) > 0;
    }

    // Authenticate user
    @Override
    public User loginUser(
            String username,
            String password) {

        if (username == null
                || username.trim().isEmpty()
                || password == null
                || password.trim().isEmpty()) {
            return null;
        }

        // Find account
        User user =
                userRepository.findByUsername(username.trim());

        if (user == null || user.isArchived()) {
            return null;
        }

        String storedHash = user.getPasswordHash();

        if (storedHash == null || storedHash.trim().isEmpty()) {
            return null;
        }

        // Verify password using BCrypt
        try {

            if (BCrypt.checkpw(password, storedHash)) {
                return user;
            }

        } catch (IllegalArgumentException e) {

            // Reject passwords stored in an invalid hash format.
            return null;
        }

        return null;
    }

    // Update username and email
    @Override
    public boolean updateUser(
            int id,
            String username,
            String email) {

        if (id <= 0 || !isValidUsername(username)
                || !isValidEmail(email)) {
            return false;
        }

        User currentUser = userRepository.findById(id);

        if (currentUser == null || currentUser.isArchived()) {
            return false;
        }

        String cleanUsername = username.trim();
        String cleanEmail = email.trim();

        // Check whether another account uses the username
        User existingUsername =
                userRepository.findByUsername(cleanUsername);

        if (existingUsername != null
                && existingUsername.getId() != id) {
            return false;
        }

        // Check whether another account uses the email
        User existingEmail =
                userRepository.findByEmail(cleanEmail);

        if (existingEmail != null
                && existingEmail.getId() != id) {
            return false;
        }

        // Update only username and email
        currentUser.setUsername(cleanUsername);
        currentUser.setEmail(cleanEmail);

        return userRepository.update(currentUser) > 0;
    }

    // Permanently delete a user
    @Override
    public boolean deleteUser(int id) {

        if (id <= 0) {
            return false;
        }

        User user = userRepository.findById(id);

        if (user == null || user.isArchived()) {
            return false;
        }

        return userRepository.deleteById(id) > 0;
    }

    // Archive user
    @Override
    public boolean archiveUser(int id) {

        if (id <= 0) {
            return false;
        }

        return userRepository.archiveById(id) > 0;
    }

    // Restore archived user
    @Override
    public boolean restoreUser(int id) {

        if (id <= 0) {
            return false;
        }

        return userRepository.restoreById(id) > 0;
    }

    // Search users
    @Override
    public List<User> searchUsers(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }

        return userRepository.searchByUsernameOrEmail(
                keyword.trim()
        );
    }

    // Validate username
    private boolean isValidUsername(String username) {

        return username != null
                && !username.trim().isEmpty()
            && username.trim().length() <= 50;
}

    // Validate email
    private boolean isValidEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        String cleanEmail = email.trim();

        int atPosition = cleanEmail.indexOf('@');
        int lastAtPosition = cleanEmail.lastIndexOf('@');
        int dotPosition = cleanEmail.lastIndexOf('.');

        return cleanEmail.length() <= 100
                && atPosition > 0
                && atPosition == lastAtPosition
                && dotPosition > atPosition + 1
                && dotPosition < cleanEmail.length() - 1
                && !cleanEmail.contains(" ");
    }
}
