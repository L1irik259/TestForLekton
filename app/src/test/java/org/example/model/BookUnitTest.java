package org.example.model;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for Book model
 */
public class BookUnitTest {
    
    @Test
    public void testBookConstruction_WithAllFields() {
        Book book = new Book(1L, "Title", "Author", 2024);
        
        assertEquals(1L, book.getId());
        assertEquals("Title", book.getTitle());
        assertEquals("Author", book.getAuthor());
        assertEquals(2024, book.getYear());
    }
    
    @Test
    public void testBookConstruction_WithoutId() {
        Book book = new Book("Title", "Author", 2024);
        
        assertEquals("Title", book.getTitle());
        assertEquals("Author", book.getAuthor());
        assertEquals(2024, book.getYear());
    }
    
    @Test
    public void testBookSetId() {
        Book book = new Book("Title", "Author", 2024);
        book.setId(5L);
        
        assertEquals(5L, book.getId());
    }
    
    @Test
    public void testBookEquality() {
        Book b1 = new Book(1L, "Title", "Author", 2024);
        Book b2 = new Book(1L, "Title", "Author", 2024);
        
        assertEquals(b1, b2);
    }
    
    @Test
    public void testBookInequality_DifferentId() {
        Book b1 = new Book(1L, "Title", "Author", 2024);
        Book b2 = new Book(2L, "Title", "Author", 2024);
        
        assertNotEquals(b1, b2);
    }
    
    @Test
    public void testBookToString() {
        Book book = new Book(1L, "Test", "Author", 2024);
        String str = book.toString();
        
        assertTrue(str.contains("Test"));
        assertTrue(str.contains("Author"));
        assertTrue(str.contains("2024"));
    }
}
