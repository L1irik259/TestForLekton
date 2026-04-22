package org.example.exception;

public class BookNotFoundException extends RuntimeException {
    private final long bookId;

    public BookNotFoundException(long bookId) {
        super("Book with id=" + bookId + " not found");
        this.bookId = bookId;
    }

    public long getBookId() {
        return bookId;
    }
}