package models;

public class Book {
    private String title;
    private String author;
    private String category;
    private boolean isAvailable;
    private String ownerEmail;

    public Book(String title, String author, String category, boolean isAvailable, String ownerEmail) {
        this.title = title;
        this.author = author;
        this.category = category;
        this.isAvailable = isAvailable;
        this.ownerEmail = ownerEmail;
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
    public String getOwnerEmail() { return ownerEmail; }
}
