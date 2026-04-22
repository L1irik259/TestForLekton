package org.example.repository;

import org.example.model.Book;

import java.util.List;
import java.util.Optional;

public interface BookQueryRepository {
    List<Book> findAll();
    Optional<Book> findByTitleAndAuthor(String title, String author);
    List<Book> findAllOrderByTitle();
    List<Book> findAllOrderByAuthor();
    List<Book> findAllOrderByYear();
    List<Book> findByTitleContainingIgnoreCase(String titlePart);
    List<Book> findByAuthorContainingIgnoreCase(String authorPart);
    List<Book> findByTitleOrAuthorContainingIgnoreCase(String query);
}
