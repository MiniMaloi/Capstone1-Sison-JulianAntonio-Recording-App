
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
            System.out.println(
                    "Validation Error: User ID is required.\n"
            );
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
            System.out.println(
                    "Validation Error: Username is not valid or empty. Try again.\n"
            );
            return false;
        }

        // Validate password
        if (password == null
                || password.trim().isEmpty()
                || password.length() < 6) {
            System.out.println(
                    "Validation Error: Password must have at least 6 characters. Try again.\n"
            );
            return false;
        }

        // Validate email
        if (!isValidEmail(email)) {
            System.out.println(
                    "Validation Error: Invalid email format. Try again.\n"
            );
            return false;
        }

        String cleanUsername = username.trim();
        String cleanEmail = email.trim();

        // Check duplicate username
        if (userRepository.findByUsername(cleanUsername) != null) {
            System.out.println(
                    "Validation Error: Username is already taken. Try again."
            );
            return false;
        }

        // Check duplicate email
        if (userRepository.findByEmail(cleanEmail) != null) {
            System.out.println(
                    "Validation Error: Email is already taken. Try again."
            );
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
            System.out.println(
                    "Login Error: Incorrect Username/Password. Try again."
            );
            return null;
        }

        // Find account
        User user =
                userRepository.findByUsername(username.trim());

        if (user == null || user.isArchived()) {
            System.out.println(
                    "Error: Account not found or is archived"
            );
            return null;
        }

        String storedHash = user.getPasswordHash();

        if (storedHash == null || storedHash.trim().isEmpty()) {
            System.out.println(
                    "Invalid Input: Password cannot be empty. Try again."
            );
            return null;
        }

        // Verify password using BCrypt
        try {

            if (BCrypt.checkpw(password, storedHash)) {
                return user;
            }

        } catch (IllegalArgumentException e) {
            System.out.println(
                    "Invalid Input: Invalid hash format. Try again."
            );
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
            System.out.println("Validation Error: Invalid input, please try again.");
            return false;
        }

        User currentUser = userRepository.findById(id);

        if (currentUser == null || currentUser.isArchived()) {
            System.out.println(
                    "Invalid Input: Blank user or user is archived. Try again."
            );
            return false;
        }

        String cleanUsername = username.trim();
        String cleanEmail = email.trim();

        // Check whether another account uses the username
        User existingUsername =
                userRepository.findByUsername(cleanUsername);

        if (existingUsername != null
                && existingUsername.getId() != id) {
            System.out.println(
                    "Validation Error: Username is already taken. Try again."
            );
            return false;
        }

        // Check whether another account uses the email
        User existingEmail =
                userRepository.findByEmail(cleanEmail);

        if (existingEmail != null
                && existingEmail.getId() != id) {
            System.out.println(
                    "Validation Error: Email is already taken. Try again."
            );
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
            System.out.println(
                    "Validation Error: Invalid User ID. Try again."
            );
            return false;
        }

        User user = userRepository.findById(id);

        if (user == null || user.isArchived()) {
            System.out.println(
                    "Validation Error: User does not exist or is archived."
            );
            return false;
        }

        if (isAdmin(user)) {
            System.out.println(
                    "Permission Error: Administrator accounts cannot be permanently deleted."
            );
            return false;
        }

        return userRepository.deleteById(id) > 0;
    }

    // Archive user
    @Override
    public boolean archiveUser(int id) {

        if (id <= 0) {
            System.out.println(
                    "Validation Error: Invalid User ID. Try again."
            );
            return false;
        }

        User user = userRepository.findById(id);

        if (user == null || user.isArchived()) {
            System.out.println(
                    "Validation Error: User does not exist or is already archived."
            );
            return false;
        }

        if (isAdmin(user)) {
            System.out.println(
                    "Permission Error: Administrator accounts cannot be archived."
            );
            return false;
        }

        return userRepository.archiveById(id) > 0;
    }

    // Restore archived user
    @Override
    public boolean restoreUser(int id) {

        if (id <= 0) {
            System.out.println(
                    "Validation Error: Invalid User ID. Try again."
            );
            return false;
        }

        return userRepository.restoreById(id) > 0;
    }

    // Search users
    @Override
    public List<User> searchUsers(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println(
                    "Validation Error: User search keyword is required."
            );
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

        if (cleanEmail.length() > 100
                || cleanEmail.contains(" ")) {
            return false;
        }

        int atPosition = cleanEmail.indexOf('@');
        int lastAtPosition = cleanEmail.lastIndexOf('@');

        if (atPosition <= 0 || atPosition != lastAtPosition) {
            return false;
        }

        String localPart = cleanEmail.substring(0, atPosition);
        String domainPart = cleanEmail.substring(atPosition + 1);

        if (cleanEmail.contains("..")) {
            return false;
        }

        if (localPart.startsWith(".")
                || localPart.endsWith(".")
                || domainPart.startsWith(".")
                || domainPart.endsWith(".")) {
            return false;
        }

        int dotPosition = domainPart.lastIndexOf('.');

        return dotPosition > 0
                && dotPosition < domainPart.length() - 1;
    }

    // Check whether the account has administrator privileges
    private boolean isAdmin(User user) {
        return user != null
                && user.getRole() != null
                && "ADMIN".equalsIgnoreCase(user.getRole().trim());
    }
}
