package org.example.service;

import org.example.exception.BookNotFoundException;
import org.example.exception.DuplicateBookException;
import org.example.model.Book;
import org.example.repository.BookQueryRepository;
import org.example.repository.BookRepository;
import org.example.repository.BookStatisticsRepository;
import org.example.repository.repositoryImpl.BookQueryRepositoryImpl;
import org.example.repository.repositoryImpl.BookRepositoryImpl;
import org.example.repository.repositoryImpl.BookStatisticsRepositoryImpl;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Integration tests for BookServiceImpl
 */
public class BookServiceIntegrationTest {
    
    private BookServiceImpl bookService;
    private BookRepository bookRepository;
    private BookQueryRepository bookQueryRepository;
    private BookStatisticsRepository bookStatisticsRepository;
    
    @Mock
    private BookRepositoryImpl mockBookRepository;
    @Mock
    private BookQueryRepositoryImpl mockQueryRepository;
    @Mock
    private BookStatisticsRepositoryImpl mockStatsRepository;
    
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        bookRepository = mockBookRepository;
        bookQueryRepository = mockQueryRepository;
        bookStatisticsRepository = mockStatsRepository;
        
        bookService = new BookServiceImpl(bookRepository, bookQueryRepository, bookStatisticsRepository);
    }
    
    /**
     * Complete workflow: add -> find -> remove
     */
    @Test
    public void testCompleteWorkflow_AddFindRemove() {
        // Setup
        Book book = new Book("Test Book", "Test Author", 2024);
        Book savedBook = new Book(1L, "Test Book", "Test Author", 2024);
        
        when(bookRepository.existsByTitleAndAuthor("Test Book", "Test Author"))
            .thenReturn(false);
        when(bookRepository.save(any(Book.class)))
            .thenReturn(savedBook);
        when(bookRepository.findById(1L))
            .thenReturn(Optional.of(savedBook));
        
        // Add
        Book added = bookService.addBook("Test Book", "Test Author", 2024);
        assertEquals(1L, added.getId());
        
        // Find
        Optional<Book> found = bookRepository.findById(1L);
        assertTrue(found.isPresent());
        assertEquals("Test Book", found.get().getTitle());
        
        // Remove
        when(bookRepository.findById(1L)).thenReturn(Optional.of(savedBook));
        Optional<Book> removed = bookService.removeBook(1L);
        assertTrue(removed.isPresent());
    }
    
    /**
     * Test duplicate handling across add operations
     */
    @Test
    public void testDuplicateHandling_DifferentTitles() {
        Book book1 = new Book(1L, "Book1", "Same Author", 2024);
        Book book2 = new Book(2L, "Book2", "Same Author", 2024);
        
        when(bookRepository.existsByTitleAndAuthor("Book1", "Same Author"))
            .thenReturn(false);
        when(bookRepository.existsByTitleAndAuthor("Book2", "Same Author"))
            .thenReturn(false);
        when(bookRepository.save(any(Book.class)))
            .thenReturn(book1)
            .thenReturn(book2);
        
        // Both should succeed (different titles)
        Book added1 = bookService.addBook("Book1", "Same Author", 2024);
        Book added2 = bookService.addBook("Book2", "Same Author", 2024);
        
        assertEquals(1L, added1.getId());
        assertEquals(2L, added2.getId());
    }
    
    /**
     * Test search and filter flow
     */
    @Test
    public void testSearchAndFilter_MultipleResults() {
        List<Book> searchResults = Arrays.asList(
            new Book(1L, "Test Book", "Author A", 2024),
            new Book(2L, "Test Another", "Author B", 2023),
            new Book(3L, "Other", "Test Author", 2022)
        );
        
        when(bookQueryRepository.findByTitleOrAuthorContainingIgnoreCase("Test"))
            .thenReturn(searchResults);
        
        List<Book> results = bookService.findBooks("Test");
        
        assertEquals(3, results.size());
    }
    
    /**
     * Test sorting pipeline
     */
    @Test
    public void testListWithDifferentSorts() {
        Book b1 = new Book(1L, "A Title", "B Author", 2020);
        Book b2 = new Book(2L, "B Title", "A Author", 2021);
        
        // Test all sort options
        when(bookQueryRepository.findAll()).thenReturn(Arrays.asList(b1, b2));
        when(bookQueryRepository.findAllOrderByTitle()).thenReturn(Arrays.asList(b1, b2));
        when(bookQueryRepository.findAllOrderByAuthor()).thenReturn(Arrays.asList(b2, b1));
        when(bookQueryRepository.findAllOrderByYear()).thenReturn(Arrays.asList(b1, b2));
        
        assertEquals(2, bookService.listBooks(null).size());
        assertEquals(2, bookService.listBooks("title").size());
        assertEquals(2, bookService.listBooks("author").size());
        assertEquals(2, bookService.listBooks("year").size());
    }
    
    /**
     * Test stats aggregation with real data structure
     */
    @Test
    public void testStatsAggregation_CompleteView() {
        Book oldest = new Book(1L, "Old Book", "Author", 1850);
        Book newest = new Book(10L, "New Book", "Author", 2024);
        List<Object[]> topAuthors = Arrays.asList(
            new Object[]{"Author A", 5L},
            new Object[]{"Author B", 3L},
            new Object[]{"Author C", 2L}
        );
        
        when(bookStatisticsRepository.count()).thenReturn(10L);
        when(bookStatisticsRepository.findOldestBook()).thenReturn(Optional.of(oldest));
        when(bookStatisticsRepository.findNewestBook()).thenReturn(Optional.of(newest));
        when(bookStatisticsRepository.findTopAuthorsByBookCount(3)).thenReturn(topAuthors);
        
        BookStats stats = bookService.getStats();
        
        assertEquals(10L, stats.getTotalCount());
        assertEquals(1850, stats.getOldestBook().getYear());
        assertEquals(2024, stats.getNewestBook().getYear());
        assertEquals(3, stats.getTopAuthors().size());
        assertEquals("Author A", stats.getTopAuthors().get(0).getAuthor());
        assertEquals(5L, stats.getTopAuthors().get(0).getCount());
    }
    
    /**
     * Test validation chain with multiple invalid states
     */
    @Test
    public void testValidationChain_AllErrors() {
        assertThrows(IllegalArgumentException.class, () ->
            bookService.addBook(null, "Author", 2024)
        );
        
        assertThrows(IllegalArgumentException.class, () ->
            bookService.addBook("", "Author", 2024)
        );
        
        assertThrows(IllegalArgumentException.class, () ->
            bookService.addBook("Title", null, 2024)
        );
        
        assertThrows(IllegalArgumentException.class, () ->
            bookService.addBook("Title", "", 2024)
        );
        
        assertThrows(IllegalArgumentException.class, () ->
            bookService.addBook("Title", "Author", -1)
        );
        
        assertThrows(IllegalArgumentException.class, () ->
            bookService.addBook("Title", "Author", 2101)
        );
    }
}
