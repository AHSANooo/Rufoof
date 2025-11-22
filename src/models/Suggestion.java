package models;

public class Suggestion {
    private String text;
    private User user;

    public Suggestion(String text, User user) {
        this.text = text;
        this.user = user;
    }

    public String getText() { return text; }
    public User getUser() { return user; }
}
