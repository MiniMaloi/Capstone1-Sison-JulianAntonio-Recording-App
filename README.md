# 🎵 Recording Studio Console Application

A Java-based console application for managing a recording studio's music catalog, including artists, albums, songs, user accounts, and playlists. Developed using Java, JDBC, and MariaDB/MySQL with a layered architecture.

This project was developed as a final application for the **Programming (Java) NC III** course.

---

## Table of Contents

1. [Features](#features)
2. [Tech Stack](#tech-stack)
3. [Architecture](#architecture)
4. [Project Structure](#project-structure)
5. [Database Design](#database-design)
6. [Use Cases and Access Control](#use-cases-and-access-control)
7. [Getting Started](#getting-started)
8. [Running the Application](#running-the-application)
9. [Sample Usage](#sample-usage)
10. [Design Decisions](#design-decisions)
11. [Learning Path: 3-Day Plan](#learning-path-3-day-plan)
12. [Troubleshooting](#troubleshooting)
13. [Author](#author)

---

## 1. Features

### Authentication and User Accounts
- User registration and login.
- BCrypt password hashing for newly registered accounts.
- Account validation and duplicate username/email checking.
- Role identification for ADMIN and USER accounts.
- Logout returns the application to the authentication menu.

### Artist Management
- Create artist records.
- View active artists.
- Update artist information.
- Search artists.
- Archive and restore artists.
- Permanently delete artist records.

### Album Management
- Create albums associated with existing artists.
- View active albums.
- Update album information.
- Search albums.
- Archive and restore albums.
- Permanently delete album records.

### Song Management
- Create songs associated with existing albums.
- View active songs.
- Update song information.
- Search songs.
- Archive and restore songs.
- Permanently delete song records.

### User Management
- View active and archived users.
- Register user accounts.
- Update usernames and email addresses.
- Search users.
- Archive and restore accounts.
- Permanently delete user records.
- Restricted to ADMIN accounts.

### Playlist Management
- Create playlists and assign an existing user as owner.
- View active playlists and their owners.
- Update playlist names and assigned owners.
- Search playlists by name.
- Archive and restore playlists.
- Permanently delete playlists.

**Current scope:** Playlist management covers playlist records. Although the database includes a `playlist_songs` junction table, the application does not yet implement adding or removing songs from playlists.

---

## 2. Tech Stack

| Component | Technology |
|---|---|
| Programming Language | Java |
| Java Source/Target Compatibility | Java 8 |
| Runtime used during development | Amazon Corretto 21 |
| Database | MariaDB through XAMPP |
| Database Access | JDBC |
| JDBC Driver | MySQL Connector/J 9.7.0 |
| Password Hashing | jBCrypt 0.4 |
| Build and Dependency Management | Apache Maven |
| IDE | IntelliJ IDEA |

---

## 3. Architecture

The application follows a layered, three-tier architecture. Each layer has a distinct responsibility to improve code organization, maintainability, and separation of concerns.

### Architecture Overview

```text
+--------------------------------------+
|             VIEW LAYER               |
|                                      |
| Menus, Scanner Input, Console Output |
+------------------+-------------------+
                   |
                   v
+--------------------------------------+
|            SERVICE LAYER             |
|                                      |
| Validation and Business Logic        |
+------------------+-------------------+
                   |
                   v
+--------------------------------------+
|          REPOSITORY LAYER            |
|                                      |
| JDBC Operations and SQL Queries      |
+------------------+-------------------+
                   |
                   v
+--------------------------------------+
|              DATABASE                |
|                                      |
|          recording_studio_db         |
+--------------------------------------+
```

### Layer Responsibilities

| Layer | Responsibility |
|---|---|
| View | Displays menus, accepts user input, and presents results and feedback. |
| Service | Performs business logic, validates inputs, and coordinates repository operations. |
| Repository | Handles database operations using JDBC and PreparedStatement. |
| Model | Represents application entities such as Artist, Album, Song, User, and Playlist. |
| Config | Provides the database connection configuration. |

### Dependency Flow

The `App.java` entry point initializes the database connection, repository implementations, service implementations, and view classes.

Dependencies are supplied through constructors, allowing each layer to communicate through defined interfaces and implementations.

---

## 4. Project Structure

```text
CS1-Sison-JulianAntonio/
│
├── database/
│   └── schema.sql
│
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── joysistvi/
│                   └── recordingapp/
│                       │
│                       ├── App.java
│                       │
│                       ├── config/
│                       │   └── DbConnection.java
│                       │
│                       ├── model/
│                       │   ├── Artist.java
│                       │   ├── Album.java
│                       │   ├── Song.java
│                       │   ├── User.java
│                       │   └── Playlist.java
│                       │
│                       ├── repository/
│                       │   ├── ArtistRepository.java
│                       │   ├── ArtistRepositoryImpl.java
│                       │   ├── AlbumRepository.java
│                       │   ├── AlbumRepositoryImpl.java
│                       │   ├── SongRepository.java
│                       │   ├── SongRepositoryImpl.java
│                       │   ├── UserRepository.java
│                       │   ├── UserRepositoryImpl.java
│                       │   ├── PlaylistRepository.java
│                       │   └── PlaylistRepositoryImpl.java
│                       │
│                       ├── service/
│                       │   ├── ArtistService.java
│                       │   ├── ArtistServiceImpl.java
│                       │   ├── AlbumService.java
│                       │   ├── AlbumServiceImpl.java
│                       │   ├── SongService.java
│                       │   ├── SongServiceImpl.java
│                       │   ├── UserService.java
│                       │   ├── UserServiceImpl.java
│                       │   ├── PlaylistService.java
│                       │   └── PlaylistServiceImpl.java
│                       │
│                       ├── view/
│                       │   ├── ArtistView.java
│                       │   ├── AlbumView.java
│                       │   ├── SongView.java
│                       │   ├── UserView.java
│                       │   └── PlaylistView.java
│                       │
│                       └── util/
│                           └── ConsoleUtils.java
├── .gitignore
├── pom.xml
└── README.md
```

---

## 5. Database Design

**Database Name:** `recording_studio_db`

**Database Management System:** MariaDB through XAMPP

**Database Schema Location:** `database/schema.sql`

### Entity Relationships

- One Artist can have multiple Albums.
- One Album can contain multiple Songs.
- One User can own multiple Playlists.
- One Playlist can be associated with multiple Songs through the `playlist_songs` junction table.

```mermaid
erDiagram
    ARTISTS ||--o{ ALBUMS : creates
    ALBUMS ||--o{ SONGS : contains
    USERS ||--o{ PLAYLISTS : owns
    PLAYLISTS ||--o{ PLAYLIST_SONGS : contains
    SONGS ||--o{ PLAYLIST_SONGS : included_in

    ARTISTS {
        int id PK
        varchar name
        boolean is_archived
    }

    ALBUMS {
        int id PK
        varchar name
        int year
        int artist_id FK
        boolean is_archived
    }

    SONGS {
        int id PK
        varchar title
        varchar genre
        varchar length
        int album_id FK
        boolean is_archived
    }

    USERS {
        int id PK
        varchar username UK
        varchar password
        varchar email UK
        varchar role
        timestamp created_at
        boolean is_archived
    }

    PLAYLISTS {
        int id PK
        varchar name
        timestamp date_created
        int user_id FK
        boolean is_archived
    }

    PLAYLIST_SONGS {
        int playlist_id PK, FK
        int song_id PK, FK
    }
```

**Note:** The diagram represents the database relationships. The playlist-to-song relationship is defined in the database schema but is not yet managed through application features.

### Database Tables

| Table | Important Columns |
|---|---|
| `artists` | `id`, `name`, `is_archived` |
| `albums` | `id`, `name`, `year`, `artist_id`, `is_archived` |
| `songs` | `id`, `title`, `genre`, `length`, `album_id`, `is_archived` |
| `users` | `id`, `username`, `password`, `email`, `role`, `created_at`, `is_archived` |
| `playlists` | `id`, `name`, `date_created`, `user_id`, `is_archived` |
| `playlist_songs` | `playlist_id`, `song_id` |

### Database Constraints

- Primary keys uniquely identify each record.
- Usernames and email addresses have unique constraints.
- Foreign keys maintain relationships between related records.
- `is_archived` identifies active and archived records.
- `AUTO_INCREMENT` generates record IDs.
- Foreign-key relationships use `ON UPDATE CASCADE`.

Permanent deletion may be prevented by foreign-key restrictions when other records still reference the selected record. Related records must be handled before deletion.

---

## 6. Use Cases and Access Control

### Actors

**Guest**
- Register an account.
- Log in.
- Exit the application.

**USER**
- Access Song Management.
- Access Artist Management.
- Access Album Management.
- Access Playlist Management.
- Log out.

**ADMIN**
- Access Song Management.
- Access Artist Management.
- Access Album Management.
- Access Playlist Management.
- Access User Management.
- Log out.

### Current Role-Based Access Control

| Feature | USER | ADMIN |
|---|:---:|:---:|
| Song Management | Yes | Yes |
| Artist Management | Yes | Yes |
| Album Management | Yes | Yes |
| Playlist Management | Yes | Yes |
| User Management | No | Yes |

**Important implementation note:** In the current version, only User Management is restricted to ADMIN. The other management menus are available to both roles. Playlist operations also accept a User ID as the owner rather than automatically limiting operations to the currently logged-in user. Per-user playlist authorization is not yet implemented.

### Account Registration

Newly registered accounts receive the default `USER` role.

To promote an account to ADMIN, an authorized database administrator can execute:

```sql
UPDATE users
SET role = 'ADMIN'
WHERE username = 'your_username';
```

Replace `your_username` with the intended account username.

---

## 7. Getting Started

### Prerequisites

Before running the application, prepare the following:

- Java Development Kit (JDK).
- IntelliJ IDEA.
- XAMPP with MySQL/MariaDB.
- Apache Maven or the Maven installation bundled with IntelliJ IDEA.
- Git.

### Step 1: Clone the Repository

```bash
git clone https://github.com/MiniMaloi/Capstone1-Sison-JulianAntonio-Recording-App.git
```

Open the cloned project folder in IntelliJ IDEA.

### Step 2: Start XAMPP

1. Open the XAMPP Control Panel.
2. Start Apache.
3. Start MySQL.
4. Confirm that the database service is running.

### Step 3: Import the Database Schema

1. Open `http://localhost/phpmyadmin`.
2. Navigate to the Import tab.
3. Select the project's `database/schema.sql` file.
4. Confirm the SQL format.
5. Click Import.

The script creates the `recording_studio_db` database and its tables.

**The schema file contains table definitions and constraints, not the application's existing records.**

### Step 4: Configure the Database Connection

Open:

```text
src/main/java/com/joysistvi/recordingapp/config/DbConnection.java
```

Review the following connection settings:

```java
private static final String URL =
        "jdbc:mysql://localhost:3306/recording_studio_db";

private static final String USER = "your_database_user";
private static final String PASSWORD = "your_database_password";
```

Update the username and password according to your local MariaDB/MySQL configuration.

Do not commit real database credentials to a public repository. The current connection class uses constants, so replace local credentials before sharing the source publicly.

### Step 5: Load Maven Dependencies

Open the Maven tool window in IntelliJ IDEA and reload the Maven project if dependencies have not loaded automatically.

The project uses:

- MySQL Connector/J
- jBCrypt

---

## 8. Running the Application

### Using IntelliJ IDEA

1. Open the project in IntelliJ IDEA.
2. Confirm that Maven dependencies have finished loading.
3. Ensure that XAMPP MySQL is running.
4. Verify the database connection settings.
5. Navigate to:

```text
src/main/java/com/joysistvi/recordingapp/App.java
```

6. Right-click `App.java`.
7. Select **Run 'App.main()'**.

### Compile the Project

If Maven is available in the terminal:

```bash
mvn clean compile
```

Alternatively, use the Maven tool window in IntelliJ IDEA:

1. Open Maven.
2. Expand Lifecycle.
3. Run `clean`.
4. Run `compile`.

---

## 9. Sample Usage

### Authentication Menu

```text
========== RECORDING STUDIO ==========
1. Register
2. Login
0. Exit

Choose an option:
```

### Registration

```text
=== REGISTRATION ===

Enter Username (0 to cancel):
Enter Password (0 to cancel):
Enter Email (0 to cancel):

Registration successful! You may now log in.
```

### Dashboard

```text
========== RECORDING STUDIO DASHBOARD ==========

Logged in as: sample_user
Role: USER

1. Song Management
2. Artist Management
3. Album Management
5. Playlist Management
0. Logout

Choose an option:
```

For ADMIN accounts, the dashboard additionally displays:

```text
4. User Management
```

### Song Management

```text
===== SONG MANAGEMENT =====
1. View Active Songs
2. Create Song
3. Update Song
4. Search Songs
5. Archive Song
6. Restore Song
7. Delete Song
0. Back
```

### Playlist Management

```text
========== PLAYLIST MANAGEMENT ==========
1. View Active Playlists
2. Create Playlist
3. Update Playlist
4. Search Playlists
5. Archive Playlist
6. Restore Playlist
7. Delete Playlist
0. Back
```

### Logout Behavior

Selecting `0. Logout` returns the user to the authentication menu. The application terminates only when the user selects `0. Exit` from the authentication menu.

---

## 10. Design Decisions

### Layered Architecture

The application separates presentation, business logic, and data access responsibilities to keep the source code organized and easier to maintain.

### Repository and Service Interfaces

Interfaces define the operations available to the application, while implementation classes handle the actual business logic and database operations.

### JDBC and PreparedStatement

Prepared statements are used for parameterized database operations to reduce SQL injection risks and handle user-supplied values safely.

### BCrypt Password Hashing

Newly registered passwords are hashed using BCrypt before they are stored in the database. Password verification uses BCrypt during login.

### Soft Deletion

The `is_archived` column allows records to be archived and restored instead of immediately removing them from the database.

### Relational Database Constraints

Primary keys, unique constraints, and foreign keys maintain data integrity between related entities.

### Song Duration

Song length is stored as text, such as `3:45`, rather than as a numeric duration.

### Playlist Relationship

The database includes a `playlist_songs` junction table to represent the many-to-many relationship between playlists and songs. Application-level operations for managing that relationship remain outside the current implementation scope.

---

## 11. Learning Path: 3-Day Plan

| Day | Focus | Learning Activities |
|---|---|---|
| Day 1 | Project Structure and Database Connectivity | Understand Java packages, model classes, Maven dependencies, JDBC, database tables, and foreign-key relationships. |
| Day 2 | CRUD and Business Logic | Study repository and service layers, PreparedStatement, validation, search, archive, restore, and permanent deletion. |
| Day 3 | Authentication, Application Flow, and Testing | Review BCrypt, login and registration, role restrictions, console navigation, end-to-end testing, GitHub documentation, and final submission preparation. |

---

## 12. Troubleshooting

| Problem | Possible Solution |
|---|---|
| Unknown database `recording_studio_db` | Import `database/schema.sql` through phpMyAdmin. |
| Access denied for database user | Verify the username and password in `DbConnection.java`. |
| Communications link failure | Confirm that XAMPP MySQL is running and the JDBC port is correct. |
| No suitable driver found | Reload Maven dependencies and confirm that MySQL Connector/J is included. |
| Maven command is not recognized | Use IntelliJ's bundled Maven tool window or configure Maven in the system PATH. |
| Duplicate username or email | Choose a username and email that are not already registered. |
| Cannot permanently delete a record | Check whether another table references the record through a foreign key. |
| Login fails | Verify the username and password. Newly registered accounts use BCrypt password hashes. |

---

## 13. Author

**Julian Antonio Tada Sison**

Student Developer
Programming (Java) NC III

GitHub: [@MiniMaloi](https://github.com/MiniMaloi)

Project Repository: [Recording Studio Console Application](https://github.com/MiniMaloi/Capstone1-Sison-JulianAntonio-Recording-App)

---

## Acknowledgements

- Course Instructor: Jareth Ronquillo
- Joysis Tech Voc Inc.
