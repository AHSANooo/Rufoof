package com.rufoof.dao;

import com.rufoof.models.Book;
import com.rufoof.utils.DatabaseConfig;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    // Create new book
    // Create new book
    public boolean createBook(Book book) {
        String sql = """
        INSERT INTO Books (isbn, title, author, publisher, publication_year, genre, 
        language, description, condition, owner_id, status)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, book.getIsbn());
            pstmt.setString(2, book.getTitle());
            pstmt.setString(3, book.getAuthor());
            pstmt.setString(4, book.getPublisher());
            pstmt.setInt(5, book.getPublicationYear());
            pstmt.setString(6, book.getGenre());
            pstmt.setString(7, book.getLanguage());
            pstmt.setString(8, book.getDescription());
            pstmt.setString(9, book.getCondition() != null ? book.getCondition().name() : null);
            pstmt.setInt(10, book.getOwnerId());
            pstmt.setString(11, book.getStatus().name());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Get the last inserted ID
                String getIdSql = "SELECT last_insert_rowid()";
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(getIdSql)) {
                    if (rs.next()) {
                        book.setBookId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating book: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Get book by ID
    public Book getBookById(int bookId) {
        String sql = "SELECT * FROM Books WHERE book_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractBookFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting book by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Get all books
    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM Books WHERE status != 'REMOVED'";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all books: " + e.getMessage());
            e.printStackTrace();
        }
        return books;
    }

    // Get books by owner
    public List<Book> getBooksByOwner(int ownerId) {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM Books WHERE owner_id = ? AND status != 'REMOVED'";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, ownerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting books by owner: " + e.getMessage());
            e.printStackTrace();
        }
        return books;
    }

    // Get books by status
    public List<Book> getBooksByStatus(Book.BookStatus status) {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM Books WHERE status = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting books by status: " + e.getMessage());
            e.printStackTrace();
        }
        return books;
    }

    // Search books (by title, author, or genre)
    public List<Book> searchBooks(String keyword) {
        List<Book> books = new ArrayList<>();
        String sql = """
            SELECT * FROM Books 
            WHERE (title LIKE ? OR author LIKE ? OR genre LIKE ?) 
            AND status != 'REMOVED'
        """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error searching books: " + e.getMessage());
            e.printStackTrace();
        }
        return books;
    }

    // Update book
    public boolean updateBook(Book book) {
        String sql = """
            UPDATE Books SET isbn = ?, title = ?, author = ?, publisher = ?, 
            publication_year = ?, genre = ?, language = ?, description = ?, 
            condition = ?, status = ? WHERE book_id = ?
        """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, book.getIsbn());
            pstmt.setString(2, book.getTitle());
            pstmt.setString(3, book.getAuthor());
            pstmt.setString(4, book.getPublisher());
            pstmt.setInt(5, book.getPublicationYear());
            pstmt.setString(6, book.getGenre());
            pstmt.setString(7, book.getLanguage());
            pstmt.setString(8, book.getDescription());
            pstmt.setString(9, book.getCondition() != null ? book.getCondition().name() : null);
            pstmt.setString(10, book.getStatus().name());
            pstmt.setInt(11, book.getBookId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating book: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Update book status
    public boolean updateBookStatus(int bookId, Book.BookStatus status) {
        String sql = "UPDATE Books SET status = ? WHERE book_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name());
            pstmt.setInt(2, bookId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating book status: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Delete book (soft delete by changing status to REMOVED)
    public boolean deleteBook(int bookId) {
        return updateBookStatus(bookId, Book.BookStatus.REMOVED);
    }

    // Hard delete book
    public boolean hardDeleteBook(int bookId) {
        String sql = "DELETE FROM Books WHERE book_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error hard deleting book: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Helper method to extract Book from ResultSet
    private Book extractBookFromResultSet(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setBookId(rs.getInt("book_id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setPublisher(rs.getString("publisher"));
        book.setPublicationYear(rs.getInt("publication_year"));
        book.setGenre(rs.getString("genre"));
        book.setLanguage(rs.getString("language"));
        book.setDescription(rs.getString("description"));

        String condition = rs.getString("condition");
        if (condition != null) {
            book.setCondition(Book.BookCondition.valueOf(condition));
        }

        book.setOwnerId(rs.getInt("owner_id"));
        book.setStatus(Book.BookStatus.valueOf(rs.getString("status")));

        String addedDate = rs.getString("added_date");
        if (addedDate != null) {
            book.setAddedDate(LocalDateTime.parse(addedDate.replace(" ", "T")));
        }

        return book;
    }
}