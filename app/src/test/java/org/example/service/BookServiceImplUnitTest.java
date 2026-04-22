 package org.example.service;

import org.example.exception.BookNotFoundException;
import org.example.exception.DuplicateBookException;
import org.example.model.Book;
import org.example.repository.BookRepository;
import org.example.repository.BookQueryRepository;
import org.example.repository.BookStatisticsRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BookServiceImpl
 */
public class BookServiceImplUnitTest {
    
    private BookServiceImpl bookService;
    
    @Mock
    private BookRepository bookRepository;
    @Mock
    private BookQueryRepository bookQueryRepository;
    @Mock
    private BookStatisticsRepository bookStatisticsRepository;
    
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        bookService = new BookServiceImpl(bookRepository, bookQueryRepository, bookStatisticsRepository);
    }
    
    // addBook tests
    
    @Test
    public void testAddBook_Success() {
        Book book = new Book("Test Book", "Test Author", 2024);
        Book savedBook = new Book(1L, "Test Book", "Test Author", 2024);
        
        when(bookRepository.existsByTitleAndAuthor("Test Book", "Test Author")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenReturn(savedBook);
        
        Book result = bookService.addBook("Test Book", "Test Author", 2024);
        
        assertEquals(1L, result.getId());
        assertEquals("Test Book", result.getTitle());
        verify(bookRepository).existsByTitleAndAuthor("Test Book", "Test Author");
        verify(bookRepository).save(any(Book.class));
    }
    
    @Test
    public void testAddBook_DuplicateBook() {
        when(bookRepository.existsByTitleAndAuthor("Duplicate", "Author"))
            .thenReturn(true);
        
        assertThrows(DuplicateBookException.class, () ->
            bookService.addBook("Duplicate", "Author", 2024)
        );
        
        verify(bookRepository, never()).save(any());
    }
    
    @Test
    public void testAddBook_EmptyTitle() {
        assertThrows(IllegalArgumentException.class, () ->
            bookService.addBook("", "Author", 2024)
        );
        verify(bookRepository, never()).save(any());
    }
    
    @Test
    public void testAddBook_EmptyAuthor() {
        assertThrows(IllegalArgumentException.class, () ->
            bookService.addBook("Title", "", 2024)
        );
        verify(bookRepository, never()).save(any());
    }
    
    @Test
    public void testAddBook_InvalidYear_Negative() {
        assertThrows(IllegalArgumentException.class, () ->
            bookService.addBook("Title", "Author", -1)
        );
    }
    
    @Test
    public void testAddBook_InvalidYear_TooFar() {
        assertThrows(IllegalArgumentException.class, () ->
            bookService.addBook("Title", "Author", 2101)
        );
    }
    
    // RemoveBook tests
    
    @Test
    public void testRemoveBook_Success() {
        Book book = new Book(1L, "Title", "Author", 2024);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        
        Optional<Book> result = bookService.removeBook(1L);
        
        assertTrue(result.isPresent());
        assertEquals("Title", result.get().getTitle());
        verify(bookRepository).deleteById(1L);
    }
    
    @Test
    public void testRemoveBook_NotFound() {
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());
        
        assertThrows(BookNotFoundException.class, () ->
            bookService.removeBook(999L)
        );
        verify(bookRepository, never()).deleteById(anyLong());
    }
    
    // listBooks Tests 
    
    @Test
    public void testListBooks_Default() {
        Book b1 = new Book(1L, "A", "Author", 2024);
        Book b2 = new Book(2L, "B", "Author", 2024);
        when(bookQueryRepository.findAll()).thenReturn(Arrays.asList(b1, b2));
        
        java.util.List<Book> result = bookService.listBooks(null);
        
        assertEquals(2, result.size());
        verify(bookQueryRepository).findAll();
    }
    
    @Test
    public void testListBooks_SortByTitle() {
        Book b1 = new Book(1L, "A", "Author", 2024);
        when(bookQueryRepository.findAllOrderByTitle()).thenReturn(Arrays.asList(b1));
        
        java.util.List<Book> result = bookService.listBooks("title");
        
        assertEquals(1, result.size());
        verify(bookQueryRepository).findAllOrderByTitle();
    }
    
    @Test
    public void testListBooks_SortByAuthor() {
        Book b1 = new Book(1L, "Title", "AA", 2024);
        when(bookQueryRepository.findAllOrderByAuthor()).thenReturn(Arrays.asList(b1));
        
        java.util.List<Book> result = bookService.listBooks("author");
        
        assertEquals(1, result.size());
        verify(bookQueryRepository).findAllOrderByAuthor();
    }
    
    @Test
    public void testListBooks_SortByYear() {
        Book b1 = new Book(1L, "Title", "Author", 2020);
        when(bookQueryRepository.findAllOrderByYear()).thenReturn(Arrays.asList(b1));
        
        java.util.List<Book> result = bookService.listBooks("year");
        
        assertEquals(1, result.size());
        verify(bookQueryRepository).findAllOrderByYear();
    }
    
    @Test
    public void testListBooks_InvalidSort() {
        assertThrows(IllegalArgumentException.class, () ->
            bookService.listBooks("invalid")
        );
    }
    
    //  FindBooks tests
    
    @Test
    public void testFindBooks_Success() {
        Book b1 = new Book(1L, "Test", "Author", 2024);
        when(bookQueryRepository.findByTitleOrAuthorContainingIgnoreCase("test"))
            .thenReturn(Arrays.asList(b1));
        
        java.util.List<Book> result = bookService.findBooks("test");
        
        assertEquals(1, result.size());
        verify(bookQueryRepository).findByTitleOrAuthorContainingIgnoreCase("test");
    }
    
    @Test
    public void testFindBooks_NotFound() {
        when(bookQueryRepository.findByTitleOrAuthorContainingIgnoreCase("xyz"))
            .thenReturn(java.util.Collections.emptyList());
        
        java.util.List<Book> result = bookService.findBooks("xyz");
        
        assertTrue(result.isEmpty());
    }
    
    // getStats Tests
    
    @Test
    public void testGetStats_Success() {
        Book oldest = new Book(1L, "Oldest", "Author", 1900);
        Book newest = new Book(2L, "Newest", "Author", 2024);
        
        when(bookStatisticsRepository.count()).thenReturn(5L);
        when(bookStatisticsRepository.findOldestBook()).thenReturn(Optional.of(oldest));
        when(bookStatisticsRepository.findNewestBook()).thenReturn(Optional.of(newest));
        when(bookStatisticsRepository.findTopAuthorsByBookCount(3))
            .thenReturn(Arrays.asList(
                new Object[]{"Author A", 3L},
                new Object[]{"Author B", 2L}
            ));
        
        BookStats stats = bookService.getStats();
        
        assertEquals(5L, stats.getTotalCount());
        assertEquals("Oldest", stats.getOldestBook().getTitle());
        assertEquals("Newest", stats.getNewestBook().getTitle());
        assertEquals(2, stats.getTopAuthors().size());
    }
    
    @Test
    public void testGetStats_EmptyLibrary() {
        when(bookStatisticsRepository.count()).thenReturn(0L);
        when(bookStatisticsRepository.findOldestBook()).thenReturn(Optional.empty());
        when(bookStatisticsRepository.findNewestBook()).thenReturn(Optional.empty());
        when(bookStatisticsRepository.findTopAuthorsByBookCount(3))
            .thenReturn(java.util.Collections.emptyList());
        
        BookStats stats = bookService.getStats();
        
        assertEquals(0L, stats.getTotalCount());
        assertNull(stats.getOldestBook());
        assertNull(stats.getNewestBook());
        assertTrue(stats.getTopAuthors().isEmpty());
    }
}
