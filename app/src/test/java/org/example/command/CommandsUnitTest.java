package org.example.command;

import org.example.exception.BookNotFoundException;
import org.example.model.Book;
import org.example.service.BookService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ListCommand, FindCommand, RemoveCommand
 */
public class CommandsUnitTest {
    
    @Mock
    private BookService bookService;
    
    // ListCommand Tests 
    
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    public void testListCommand_NoSort() {
        Book b1 = new Book(1L, "Book1", "Author", 2024);
        Book b2 = new Book(2L, "Book2", "Author", 2024);
        
        ListCommand cmd = new ListCommand(bookService);
        when(bookService.listBooks(null)).thenReturn(Arrays.asList(b1, b2));
        
        String result = cmd.execute(new String[]{});
        
        assertTrue(result.contains("Total books: 2"));
        assertTrue(result.contains("Book1"));
        verify(bookService).listBooks(null);
    }
    
    @Test
    public void testListCommand_WithSort() {
        Book b1 = new Book(1L, "Book", "Author", 2024);
        ListCommand cmd = new ListCommand(bookService);
        when(bookService.listBooks("title")).thenReturn(Arrays.asList(b1));
        
        String result = cmd.execute(new String[]{"title"});
        
        assertTrue(result.contains("Total books: 1"));
        verify(bookService).listBooks("title");
    }
    
    @Test
    public void testListCommand_Empty() {
        ListCommand cmd = new ListCommand(bookService);
        when(bookService.listBooks(null)).thenReturn(Collections.emptyList());
        
        String result = cmd.execute(new String[]{});
        
        assertTrue(result.contains("empty"));
    }
    
    @Test
    public void testListCommand_InvalidSort() {
        ListCommand cmd = new ListCommand(bookService);
        
        String result = cmd.execute(new String[]{"invalid"});
        
        assertTrue(result.contains("Error"));
        verify(bookService, never()).listBooks(any());
    }
    
    // FindCommand Tests
    
    @Test
    public void testFindCommand_Success() {
        Book b1 = new Book(1L, "Test", "Author", 2024);
        FindCommand cmd = new FindCommand(bookService);
        when(bookService.findBooks("Test")).thenReturn(Arrays.asList(b1));
        
        String result = cmd.execute(new String[]{"Test"});
        
        assertTrue(result.contains("Found 1"));
        assertTrue(result.contains("Test"));
        verify(bookService).findBooks("Test");
    }
    
    @Test
    public void testFindCommand_NoResults() {
        FindCommand cmd = new FindCommand(bookService);
        when(bookService.findBooks("xyz")).thenReturn(Collections.emptyList());
        
        String result = cmd.execute(new String[]{"xyz"});
        
        assertTrue(result.contains("No books found"));
    }
    
    @Test
    public void testFindCommand_NoArguments() {
        FindCommand cmd = new FindCommand(bookService);
        
        String result = cmd.execute(new String[]{});
        
        assertTrue(result.contains("Error"));
    }
    
    // RemoveCommand Tests
    
    @Test
    public void testRemoveCommand_Success() {
        Book b1 = new Book(1L, "Title", "Author", 2024);
        RemoveCommand cmd = new RemoveCommand(bookService);
        when(bookService.removeBook(1L)).thenReturn(java.util.Optional.of(b1));
        
        String result = cmd.execute(new String[]{"1"});
        
        assertTrue(result.contains("Book removed"));
        verify(bookService).removeBook(1L);
    }
    
    @Test
    public void testRemoveCommand_InvalidId() {
        RemoveCommand cmd = new RemoveCommand(bookService);
        
        String result = cmd.execute(new String[]{"invalid"});
        
        assertTrue(result.contains("Error"));
        assertTrue(result.contains("valid integer"));
    }
    
    @Test
    public void testRemoveCommand_NotFound() {
        RemoveCommand cmd = new RemoveCommand(bookService);
        when(bookService.removeBook(999L))
            .thenThrow(new BookNotFoundException(999L));
        
        String result = cmd.execute(new String[]{"999"});
        
        assertTrue(result.contains("Error"));
    }
    
    // StatsCommand Tests
    
    @Test
    public void testStatsCommand() {
        Book oldest = new Book(1L, "Old", "Author", 1900);
        Book newest = new Book(2L, "New", "Author", 2024);
        
        StatsCommand cmd = new StatsCommand(bookService);
        org.example.service.BookStats stats = new org.example.service.BookStats(
            5L, oldest, newest,
            Arrays.asList(new org.example.service.BookStats.AuthorCount("Author", 5L))
        );
        when(bookService.getStats()).thenReturn(stats);
        
        String result = cmd.execute(new String[]{});
        
        assertTrue(result.contains("Statistics"));
        assertTrue(result.contains("Total books: 5"));
        assertTrue(result.contains("Old"));
        assertTrue(result.contains("New"));
    }
}
