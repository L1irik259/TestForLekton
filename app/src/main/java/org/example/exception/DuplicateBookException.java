package org.example.exception;

public class DuplicateBookException extends RuntimeException {
    private final String title;
    private final String author;

    public DuplicateBookException(String title, String author) {
        super("Book with title='" + title + "' and author='" + author + "' already exists");
        this.title = title;
        this.author = author;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }
}