package org.example.repository;

import org.example.model.Book;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository {
    Book save(Book book);
    Optional<Book> findById(long id);
    void deleteById(long id);
    boolean existsByTitleAndAuthor(String title, String author);
    Long getMaxId();
    Long getNextId();
}