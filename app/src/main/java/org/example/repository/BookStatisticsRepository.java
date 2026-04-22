package org.example.repository;

import org.example.model.Book;

import java.util.List;
import java.util.Optional;

public interface BookStatisticsRepository {
    long count();
    Long getMaxId();
    Long getNextId();
    Optional<Book> findOldestBook();
    Optional<Book> findNewestBook();
    List<Object[]> findTopAuthorsByBookCount(int limit);
}
