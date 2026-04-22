package org.example.command;

import org.example.exception.DuplicateBookException;
import org.example.model.Book;
import org.example.service.BookService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AddCommand
 */
public class AddCommandUnitTest {
    
    private AddCommand addCommand;
    
    @Mock
    private BookService bookService;
    
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        addCommand = new AddCommand(bookService);
    }
    
    @Test
    public void testAddCommand_Success() {
        Book savedBook = new Book(1L, "Test Book", "Test Author", 2024);
        when(bookService.addBook("Test Book", "Test Author", 2024))
            .thenReturn(savedBook);
        
        String result = addCommand.execute(new String[]{"Test Book", "Test Author", "2024"});
        
        assertTrue(result.contains("Book added"));
        assertTrue(result.contains("Test Book"));
        verify(bookService).addBook("Test Book", "Test Author", 2024);
    }
    
    @Test
    public void testAddCommand_InvalidArguments_TooFew() {
        String result = addCommand.execute(new String[]{"Book", "Author"});
        
        assertTrue(result.contains("Error"));
        assertTrue(result.contains("3 arguments"));
        verify(bookService, never()).addBook(any(), any(), anyInt());
    }
    
    @Test
    public void testAddCommand_InvalidArguments_TooMany() {
        String result = addCommand.execute(new String[]{"Book", "Author", "2024", "Extra"});
        
        assertTrue(result.contains("Error"));
        verify(bookService, never()).addBook(any(), any(), anyInt());
    }
    
    @Test
    public void testAddCommand_InvalidYear_NotNumber() {
        String result = addCommand.execute(new String[]{"Book", "Author", "invalid"});
        
        assertTrue(result.contains("Error"));
        assertTrue(result.contains("valid integer"));
        verify(bookService, never()).addBook(any(), any(), anyInt());
    }
    
    @Test
    public void testAddCommand_DuplicateException() {
        when(bookService.addBook("Dup", "Author", 2024))
            .thenThrow(new DuplicateBookException("Dup", "Author"));
        
        String result = addCommand.execute(new String[]{"Dup", "Author", "2024"});
        
        assertTrue(result.contains("Error"));
        assertTrue(result.contains("already exists"));
    }
    
    @Test
    public void testGetName() {
        assertEquals("ADD", addCommand.getName());
    }
    
    @Test
    public void testGetUsage() {
        assertTrue(addCommand.getUsage().contains("ADD"));
        assertTrue(addCommand.getUsage().contains("<title>"));
    }
}
