package com.rufoof.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConfig {

    private static final String DB_URL = "jdbc:sqlite:rufoof.db";
    private static Connection connection = null;

    // Get database connection
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
                System.out.println("Database connected successfully!");
            }
        } catch (SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
            e.printStackTrace();
        }
        return connection;
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Create Users table (updated - user_type now supports REGULAR and ADMIN only)
            String createUsersTable = """
            CREATE TABLE IF NOT EXISTS Users (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                username VARCHAR(50) UNIQUE NOT NULL,
                password VARCHAR(255) NOT NULL,
                email VARCHAR(100) UNIQUE NOT NULL,
                full_name VARCHAR(100) NOT NULL,
                contact_info VARCHAR(50),
                address TEXT,
                user_type VARCHAR(20) DEFAULT 'REGULAR' CHECK(user_type IN ('REGULAR', 'ADMIN')),
                rating REAL DEFAULT 0.0,
                status VARCHAR(20) DEFAULT 'PENDING' CHECK(status IN ('PENDING', 'ACTIVE', 'SUSPENDED', 'BANNED')),
                registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                last_login TIMESTAMP
            );
        """;

            // Create Books table
            String createBooksTable = """
            CREATE TABLE IF NOT EXISTS Books (
                book_id INTEGER PRIMARY KEY AUTOINCREMENT,
                isbn VARCHAR(20),
                title VARCHAR(255) NOT NULL,
                author VARCHAR(255) NOT NULL,
                publisher VARCHAR(100),
                publication_year INTEGER,
                genre VARCHAR(50),
                language VARCHAR(30),
                description TEXT,
                condition VARCHAR(20) CHECK(condition IN ('NEW', 'GOOD', 'FAIR', 'POOR')),
                owner_id INTEGER NOT NULL,
                status VARCHAR(20) DEFAULT 'AVAILABLE' CHECK(status IN ('AVAILABLE', 'ON_LOAN', 'RESERVED', 'REMOVED')),
                added_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (owner_id) REFERENCES Users(user_id)
            );
        """;

            // Create Loans table
            String createLoansTable = """
            CREATE TABLE IF NOT EXISTS Loans (
                loan_id INTEGER PRIMARY KEY AUTOINCREMENT,
                book_id INTEGER NOT NULL,
                borrower_id INTEGER NOT NULL,
                lender_id INTEGER NOT NULL,
                loan_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                due_date TIMESTAMP NOT NULL,
                return_date TIMESTAMP,
                status VARCHAR(20) DEFAULT 'PENDING' CHECK(status IN ('PENDING', 'APPROVED', 'ON_LOAN', 'RETURNED', 'REJECTED', 'OVERDUE')),
                FOREIGN KEY (book_id) REFERENCES Books(book_id),
                FOREIGN KEY (borrower_id) REFERENCES Users(user_id),
                FOREIGN KEY (lender_id) REFERENCES Users(user_id)
            );
        """;

            // Create Reservations table
            String createReservationsTable = """
            CREATE TABLE IF NOT EXISTS Reservations (
                reservation_id INTEGER PRIMARY KEY AUTOINCREMENT,
                book_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                reservation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                queue_position INTEGER,
                status VARCHAR(20) DEFAULT 'ACTIVE' CHECK(status IN ('ACTIVE', 'FULFILLED', 'CANCELLED')),
                FOREIGN KEY (book_id) REFERENCES Books(book_id),
                FOREIGN KEY (user_id) REFERENCES Users(user_id)
            );
        """;

            // Create Fines table
            String createFinesTable = """
            CREATE TABLE IF NOT EXISTS Fines (
                fine_id INTEGER PRIMARY KEY AUTOINCREMENT,
                loan_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                amount REAL NOT NULL,
                reason TEXT,
                issue_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                due_date TIMESTAMP,
                payment_date TIMESTAMP,
                status VARCHAR(20) DEFAULT 'UNPAID' CHECK(status IN ('UNPAID', 'PAID', 'WAIVED')),
                FOREIGN KEY (loan_id) REFERENCES Loans(loan_id),
                FOREIGN KEY (user_id) REFERENCES Users(user_id)
            );
        """;

            // Create Ratings table
            String createRatingsTable = """
            CREATE TABLE IF NOT EXISTS Ratings (
                rating_id INTEGER PRIMARY KEY AUTOINCREMENT,
                loan_id INTEGER NOT NULL,
                rater_id INTEGER NOT NULL,
                rated_id INTEGER NOT NULL,
                rating_value INTEGER CHECK(rating_value BETWEEN 1 AND 5),
                feedback TEXT,
                rating_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (loan_id) REFERENCES Loans(loan_id),
                FOREIGN KEY (rater_id) REFERENCES Users(user_id),
                FOREIGN KEY (rated_id) REFERENCES Users(user_id)
            );
        """;

            // Create Notifications table
            String createNotificationsTable = """
            CREATE TABLE IF NOT EXISTS Notifications (
                notification_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                title VARCHAR(100) NOT NULL,
                message TEXT NOT NULL,
                notification_type VARCHAR(30),
                is_read BOOLEAN DEFAULT 0,
                created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES Users(user_id)
            );
        """;

            // Create Suggestions table
            String createSuggestionsTable = """
            CREATE TABLE IF NOT EXISTS Suggestions (
                suggestion_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                title VARCHAR(100) NOT NULL,
                description TEXT NOT NULL,
                status VARCHAR(20) DEFAULT 'SUBMITTED' CHECK(status IN ('SUBMITTED', 'REVIEWED', 'IMPLEMENTED', 'REJECTED')),
                submitted_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES Users(user_id)
            );
        """;

            // Execute all CREATE TABLE statements
            stmt.execute(createUsersTable);
            stmt.execute(createBooksTable);
            stmt.execute(createLoansTable);
            stmt.execute(createReservationsTable);
            stmt.execute(createFinesTable);
            stmt.execute(createRatingsTable);
            stmt.execute(createNotificationsTable);
            stmt.execute(createSuggestionsTable);

            System.out.println("Database tables created successfully!");

            // Insert default admin user if not exists
            insertDefaultAdmin(conn);

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Insert default admin user
    private static void insertDefaultAdmin(Connection conn) {
        String checkAdmin = "SELECT COUNT(*) FROM Users WHERE user_type = 'ADMIN'";
        String insertAdmin = """
            INSERT INTO Users (username, password, email, full_name, user_type, status)
            VALUES ('admin', 'admin123', 'admin@rufoof.com', 'System Administrator', 'ADMIN', 'ACTIVE')
        """;

        try (Statement stmt = conn.createStatement()) {
            var rs = stmt.executeQuery(checkAdmin);
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute(insertAdmin);
                System.out.println("Default admin user created (username: admin, password: admin123)");
            }
        } catch (SQLException e) {
            System.err.println("Error creating default admin: " + e.getMessage());
        }
    }

    // Close database connection
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}