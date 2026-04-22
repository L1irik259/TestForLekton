package org.example.service;

import org.example.exception.BookNotFoundException;
import org.example.exception.DuplicateBookException;
import org.example.model.Book;
import org.example.repository.BookRepository;
import org.example.repository.BookQueryRepository;
import org.example.repository.BookStatisticsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {
    
    private static final Logger logger = LoggerFactory.getLogger(BookServiceImpl.class);
    
    private final BookRepository bookRepository;
    private final BookQueryRepository bookQueryRepository;
    private final BookStatisticsRepository bookStatisticsRepository;
    
    public BookServiceImpl(BookRepository bookRepository,
                         BookQueryRepository bookQueryRepository,
                         BookStatisticsRepository bookStatisticsRepository) {
        this.bookRepository = bookRepository;
        this.bookQueryRepository = bookQueryRepository;
        this.bookStatisticsRepository = bookStatisticsRepository;
        logger.info("BookService initialized");
    }
    
    @Override
    public Book addBook(String title, String author, int year) {
        validateBookInput(title, author, year);
        
        if (bookRepository.existsByTitleAndAuthor(title, author)) {
            throw new DuplicateBookException(title, author);
        }
        
        Book book = new Book(title, author, year);
        Book savedBook = bookRepository.save(book);
        
        logger.info("Book added: {}", savedBook);
        return savedBook;
    }
    
    @Override
    public Optional<Book> removeBook(long id) {
        Optional<Book> book = bookRepository.findById(id);
        
        if (book.isEmpty()) {
            throw new BookNotFoundException(id);
        }
        
        bookRepository.deleteById(id);
        logger.info("Book removed: {}", book.get());
        
        return book;
    }
    
    @Override
    public List<Book> listBooks(String sort) {
        if (sort == null || sort.isEmpty()) {
            return bookQueryRepository.findAll();
        }
        
        return switch (sort.toLowerCase()) {
            case "title" -> bookQueryRepository.findAllOrderByTitle();
            case "author" -> bookQueryRepository.findAllOrderByAuthor();
            case "year" -> bookQueryRepository.findAllOrderByYear();
            default -> throw new IllegalArgumentException("Invalid sort option: " + sort + 
                ". Supported options: title, author, year");
        };
    }
    
    @Override
    public List<Book> findBooks(String query) {
        return bookQueryRepository.findByTitleOrAuthorContainingIgnoreCase(query);
    }
    
    @Override
    public BookStats getStats() {
        long totalCount = bookStatisticsRepository.count();
        
        Optional<Book> oldestBookOpt = bookStatisticsRepository.findOldestBook();
        Optional<Book> newestBookOpt = bookStatisticsRepository.findNewestBook();
        
        List<Object[]> topAuthorsRaw = bookStatisticsRepository.findTopAuthorsByBookCount(3);
        List<BookStats.AuthorCount> topAuthors = topAuthorsRaw.stream()
            .map(arr -> new BookStats.AuthorCount((String) arr[0], ((Number) arr[1]).longValue()))
            .collect(Collectors.toList());
        
        return new BookStats(
            totalCount,
            oldestBookOpt.orElse(null),
            newestBookOpt.orElse(null),
            topAuthors
        );
    }
    
    private void validateBookInput(String title, String author, int year) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty");
        }
        if (year < 0 || year > 2100) {
            throw new IllegalArgumentException("Invalid year: " + year);
        }
    }
}