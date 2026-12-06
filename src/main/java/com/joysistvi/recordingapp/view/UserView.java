package com.joysistvi.recordingapp.view;

import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.service.UserService;

import java.util.List;
import java.util.Scanner;

public class UserView {

    private final UserService userService;
    private final Scanner scanner;
    private User currentUser;

    public UserView(
            UserService userService,
            Scanner scanner) {

        this.userService = userService;
        this.scanner = scanner;
    }


    public void handleMenu() {

        // Only administrators can manage user accounts
        if (currentUser == null
                || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {

            System.out.println("Access denied. Administrator privileges required.");
            return;
        }

        while (true) {

            System.out.println("\n========== USER MANAGEMENT ==========");
            System.out.println("1. View Active Users");
            System.out.println("2. Register User");
            System.out.println("3. Update User");
            System.out.println("4. Search Users");
            System.out.println("5. Archive User");
            System.out.println("6. Restore User");
            System.out.println("7. Delete User");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");

            switch (choice) {

                case 1:
                    displayActiveUsers();
                    break;

                case 2:
                    promptRegisterUser();
                    break;

                case 3:
                    promptUpdateUser();
                    break;

                case 4:
                    promptSearchUsers();
                    break;

                case 5:
                    promptArchiveUser(currentUser);
                    break;

                case 6:
                    promptRestoreUser();
                    break;

                case 7:
                    promptDeleteUser(currentUser);
                    break;

                case 0:
                    System.out.println("Returning to Dashboard...");
                    return;

                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private int promptForInt(String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);

            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid input. Please enter a number."
                );
            }
        }
    }


    // Register account
    private void promptRegisterUser() {

        while (true) {

            System.out.println("\n=== USER REGISTRATION ===");
            System.out.println("0. Back");

            System.out.print("Enter Username: ");
            String username = scanner.nextLine();

            if (username.trim().equals("0")) {
                return;
            }

            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            if (password.equals("0")) {
                return;
            }

            System.out.print("Enter Email: ");
            String email = scanner.nextLine();

            if (email.trim().equals("0")) {
                return;
            }

            boolean created = userService.createUser(
                    username,
                    password,
                    email
            );

            if (created) {

                System.out.println(
                        "\nAccount registered successfully!"
                );

                return;

            } else {

                System.out.println(
                        "\nRegistration failed."
                                + " Check your inputs or existing account details."
                );
            }
        }
    }

/*    // Login account
    private void promptLoginUser() {

        while (true) {

            System.out.println("\n=== USER LOGIN ===");
            System.out.println("0. Back");

            System.out.print("Enter Username: ");
            String username = scanner.nextLine();

            if (username.trim().equals("0")) {
                return;
            }

            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            if (password.equals("0")) {
                return;
            }

            User user = userService.loginUser(
                    username,
                    password
            );

            if (user != null) {

                String role = user.getRole();

                if ("ADMIN".equalsIgnoreCase(role)) {

                    System.out.println("\nLogin successful!");
                    System.out.println(
                            "Welcome, " + user.getUsername() + "!"
                    );
                    System.out.println("Role: " + role);

                    showAdminSession(user);

                } else if ("USER".equalsIgnoreCase(role)) {

                    System.out.println("\nLogin successful!");
                    System.out.println(
                            "Welcome, " + user.getUsername() + "!"
                    );
                    System.out.println("Role: " + role);

                    showUserSession(user);

                } else {

                    System.out.println(
                            "\nLogin denied. This account has an unsupported role."
                    );
                }

                return;

            } else {

                System.out.println(
                        "\nLogin failed. Invalid credentials"
                                + " or account unavailable."
                );
            }
        }
    }*/

/*    // Basic authenticated session
    private void showUserSession(User user) {

        while (true) {

            System.out.println("\n=== ACCOUNT SESSION ===");
            System.out.println(
                    "Logged in as: " + user.getUsername()
            );

            System.out.println("1. View My Profile");
            System.out.println("0. Logout");

            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    System.out.println("\n=== MY PROFILE ===");
                    System.out.println("User ID: " + user.getId());
                    System.out.println("Username: " + user.getUsername());
                    System.out.println("Email: " + user.getEmail());
                    System.out.println("Role: " + user.getRole());
                    System.out.println("Created At: " + user.getCreatedAt());
                    break;

                case "0":
                    System.out.println("Logging out...");
                    return;

                default:
                    System.out.println(
                            "Invalid choice. Please try again."
                    );
            }
        }
    }*/

/*
    // Administrator session
    private void showAdminSession(User admin) {

        while (true) {

            System.out.println("\n================================");
            System.out.println("       ADMINISTRATOR PANEL");
            System.out.println("================================");
            System.out.println("Logged in as: " + admin.getUsername());
            System.out.println("--------------------------------");
            System.out.println("1. View Active Users");
            System.out.println("2. Update User");
            System.out.println("3. Delete User");
            System.out.println("4. Archive User");
            System.out.println("5. View Archived Users");
            System.out.println("6. Restore User");
            System.out.println("7. Search Users");
            System.out.println("0. Logout");
            System.out.println("================================");

            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    displayActiveUsers();
                    break;

                case "2":
                    promptUpdateUser();
                    break;

                case "3":
                    promptDeleteUser(admin);
                    break;

                case "4":
                    promptArchiveUser(admin);
                    break;

                case "5":
                    displayArchivedUsers();
                    break;

                case "6":
                    promptRestoreUser();
                    break;

                case "7":
                    promptSearchUsers();
                    break;

                case "0":
                    System.out.println("Administrator logged out.");
                    return;

                default:
                    System.out.println(
                            "Invalid choice. Please select from 0 to 7."
                    );
            }
        }
    }
*/

    // Display active users
    private void displayActiveUsers() {

        List<User> users = userService.getAllActiveUsers();

        displayActiveUsers(users);
    }

    // Display active users using an existing list
    private void displayActiveUsers(List<User> users) {

        System.out.println("\n=== ACTIVE USERS ===");

        if (users.isEmpty()) {
            System.out.println("No active users found.");
            return;
        }

        System.out.printf(
                "%-5s %-20s %-30s %-10s %-22s%n",
                "ID", "Username", "Email", "Role", "Created At"
        );

        for (User user : users) {

            System.out.printf(
                    "%-5d %-20s %-30s %-10s %-22s%n",
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getRole(),
                    user.getCreatedAt()
            );
        }
    }

    // Update user
    private void promptUpdateUser() {

        while (true) {

            List<User> users = userService.getAllActiveUsers();

            displayActiveUsers(users);

            if (users.isEmpty()) {
                return;
            }

            System.out.println("\n0. Back");
            System.out.print("Enter User ID to update: ");

            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                return;
            }

            int id;

            try {
                id = Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Enter a numeric ID."
                );
                continue;
            }

            User selectedUser = userService.getUserById(id);

            if (selectedUser == null || selectedUser.isArchived()) {

                System.out.println(
                        "Active user not found. Please try again."
                );
                continue;
            }

            System.out.println("\n=== SELECTED USER ===");
            System.out.println("User ID: " + selectedUser.getId());
            System.out.println("Username: " + selectedUser.getUsername());
            System.out.println("Email: " + selectedUser.getEmail());
            System.out.println("Role: " + selectedUser.getRole());

            System.out.println("\n0. Back");
            System.out.print("Enter New Username: ");

            String username = scanner.nextLine();

            if (username.trim().equals("0")) {
                return;
            }

            System.out.print("Enter New Email: ");

            String email = scanner.nextLine();

            if (email.trim().equals("0")) {
                return;
            }

            boolean updated = userService.updateUser(
                    id,
                    username,
                    email
            );

            if (updated) {

                System.out.println("\nUser updated successfully!");

                displayActiveUsers();

                return;

            } else {

                System.out.println(
                        "\nUnable to update user. Check the username, "
                                + "email, and possible duplicate accounts."
                );
            }
        }
    }

    // Delete user
    private void promptDeleteUser(User admin) {

        while (true) {

            List<User> users = userService.getAllActiveUsers();

            displayActiveUsers(users);

            if (users.isEmpty()) {
                return;
            }

            System.out.println("\n0. Back");
            System.out.print("Enter User ID to delete: ");

            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                return;
            }

            int id;

            try {
                id = Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Enter a numeric User ID."
                );
                continue;
            }

            User selectedUser = userService.getUserById(id);

            if (selectedUser == null || selectedUser.isArchived()) {

                System.out.println(
                        "Active user not found. Please try again."
                );
                continue;
            }

            if (selectedUser.getId() == admin.getId()) {

                System.out.println(
                        "You cannot delete the account currently logged in."
                );
                continue;
            }

            System.out.println("\n=== SELECTED USER ===");
            System.out.println("User ID: " + selectedUser.getId());
            System.out.println("Username: " + selectedUser.getUsername());
            System.out.println("Email: " + selectedUser.getEmail());
            System.out.println("Role: " + selectedUser.getRole());
            System.out.println("Created At: " + selectedUser.getCreatedAt());

            boolean confirmed = confirmAction(
                    "Permanently delete '"
                            + selectedUser.getUsername()
                            + "' (ID: " + id + ")?"
            );

            if (!confirmed) {

                System.out.println("Deletion cancelled.");
                return;
            }

            boolean deleted = userService.deleteUser(id);

            if (deleted) {

                System.out.println("\nUser deleted successfully!");

                displayActiveUsers();

                return;

            } else {

                System.out.println(
                        "\nUnable to delete user. Please try again."
                );
            }
        }
    }

    // Confirm delete or archive/restore actions
    private boolean confirmAction(String message) {

        while (true) {

            System.out.print(message + " (Y/N, 0 to go back): ");

            String answer = scanner.nextLine().trim();

            if (answer.equalsIgnoreCase("Y")) {
                return true;
            }

            if (answer.equalsIgnoreCase("N") || answer.equals("0")) {
                return false;
            }

            System.out.println(
                    "Invalid choice. Please enter Y, N, or 0."
            );
        }
    }

    // Display archived users
    private void displayArchivedUsers() {

        List<User> users = userService.getAllArchivedUsers();

        displayArchivedUsers(users);
    }

    // Display archived users using an existing list
    private void displayArchivedUsers(List<User> users) {

        System.out.println("\n=== ARCHIVED USERS ===");

        if (users.isEmpty()) {
            System.out.println("No archived users found.");
            return;
        }

        System.out.printf(
                "%-5s %-20s %-30s %-10s %-22s%n",
                "ID", "Username", "Email", "Role", "Created At"
        );

        for (User user : users) {

            System.out.printf(
                    "%-5d %-20s %-30s %-10s %-22s%n",
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getRole(),
                    user.getCreatedAt()
            );
        }
    }

    // Archive user
    private void promptArchiveUser(User admin) {

        while (true) {

            List<User> users = userService.getAllActiveUsers();

            displayActiveUsers(users);

            if (users.isEmpty()) {
                return;
            }

            System.out.println("\n0. Back");
            System.out.print("Enter User ID to archive: ");

            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                return;
            }

            int id;

            try {
                id = Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Enter a numeric User ID."
                );
                continue;
            }

            User selectedUser = userService.getUserById(id);

            if (selectedUser == null || selectedUser.isArchived()) {

                System.out.println(
                        "Active user not found. Please try again."
                );
                continue;
            }

            if (selectedUser.getId() == admin.getId()) {

                System.out.println(
                        "You cannot archive the account currently logged in."
                );
                continue;
            }

            System.out.println("\n=== SELECTED USER ===");
            System.out.println("User ID: " + selectedUser.getId());
            System.out.println("Username: " + selectedUser.getUsername());
            System.out.println("Email: " + selectedUser.getEmail());
            System.out.println("Role: " + selectedUser.getRole());
            System.out.println("Created At: " + selectedUser.getCreatedAt());

            boolean confirmed = confirmAction(
                    "Archive '" + selectedUser.getUsername()
                            + "' (ID: " + id + ")?"
            );

            if (!confirmed) {

                System.out.println("Archiving cancelled.");
                return;
            }

            boolean archived = userService.archiveUser(id);

            if (archived) {

                System.out.println("\nUser archived successfully!");

                displayActiveUsers();
                displayArchivedUsers();

                return;

            } else {

                System.out.println(
                        "\nUnable to archive user. Please try again."
                );
            }
        }
    }

    // Restore user
    private void promptRestoreUser() {

        while (true) {

            List<User> users = userService.getAllArchivedUsers();

            displayArchivedUsers(users);

            if (users.isEmpty()) {
                return;
            }

            System.out.println("\n0. Back");
            System.out.print("Enter User ID to restore: ");

            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                return;
            }

            int id;

            try {
                id = Integer.parseInt(input);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Enter a numeric User ID."
                );
                continue;
            }

            User selectedUser = userService.getUserById(id);

            if (selectedUser == null || !selectedUser.isArchived()) {

                System.out.println(
                        "Archived user not found. Please try again."
                );
                continue;
            }

            System.out.println("\n=== SELECTED ARCHIVED USER ===");
            System.out.println("User ID: " + selectedUser.getId());
            System.out.println("Username: " + selectedUser.getUsername());
            System.out.println("Email: " + selectedUser.getEmail());
            System.out.println("Role: " + selectedUser.getRole());
            System.out.println("Created At: " + selectedUser.getCreatedAt());

            boolean confirmed = confirmAction(
                    "Restore '" + selectedUser.getUsername()
                            + "' (ID: " + id + ")?"
            );

            if (!confirmed) {

                System.out.println("Restoration cancelled.");
                return;
            }

            boolean restored = userService.restoreUser(id);

            if (restored) {

                System.out.println("\nUser restored successfully!");

                displayActiveUsers();
                displayArchivedUsers();

                return;

            } else {

                System.out.println(
                        "\nUnable to restore user. Please try again."
                );
            }
        }
    }

    // Search users
    private void promptSearchUsers() {

        while (true) {

            System.out.println("\n=== SEARCH USERS ===");
            System.out.println("0. Back");

            System.out.print("Enter Username or Email: ");

            String keyword = scanner.nextLine().trim();

            if (keyword.equals("0")) {
                return;
            }

            if (keyword.isEmpty()) {

                System.out.println(
                        "Search keyword cannot be empty."
                );
                continue;
            }

            List<User> users = userService.searchUsers(keyword);

            System.out.println("\n=== USER SEARCH RESULTS ===");

            if (users.isEmpty()) {

                System.out.println(
                        "No users found matching: " + keyword
                );

            } else {

                System.out.printf(
                        "%-5s %-20s %-30s %-10s %-22s%n",
                        "ID", "Username", "Email", "Role", "Created At"
                );

                for (User user : users) {

                    System.out.printf(
                            "%-5d %-20s %-30s %-10s %-22s%n",
                            user.getId(),
                            user.getUsername(),
                            user.getEmail(),
                            user.getRole(),
                            user.getCreatedAt()
                    );
                }
            }

            System.out.println(
                    "\nPress ENTER to search again or enter 0 to go back."
            );

            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                return;
            }

            if (!choice.isEmpty()) {

                System.out.println(
                        "Invalid choice. Press ENTER or enter 0."
                );
            }
        }
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }
}