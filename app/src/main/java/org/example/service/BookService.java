package org.example.service;

import org.example.model.Book;

import java.util.List;
import java.util.Optional;

public interface BookService {
    Book addBook(String title, String author, int year);
    Optional<Book> removeBook(long id);
    List<Book> listBooks(String sort);
    List<Book> findBooks(String query);
    BookStats getStats();
}