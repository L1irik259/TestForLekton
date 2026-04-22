package org.example.service;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for BookStats model and AuthorCount
 */
public class BookStatsUnitTest {
    
    @Test
    public void testBookStatsConstruction() {
        org.example.model.Book oldest = new org.example.model.Book(1L, "Old", "Author1", 1900);
        org.example.model.Book newest = new org.example.model.Book(2L, "New", "Author2", 2024);
        List<BookStats.AuthorCount> topAuthors = new ArrayList<>();
        
        BookStats stats = new BookStats(10L, oldest, newest, topAuthors);
        
        assertEquals(10L, stats.getTotalCount());
        assertEquals(oldest, stats.getOldestBook());
        assertEquals(newest, stats.getNewestBook());
        assertEquals(0, stats.getTopAuthors().size());
    }
    
    @Test
    public void testBookStatsWithTopAuthors() {
        org.example.model.Book book = new org.example.model.Book(1L, "Title", "Author", 2024);
        List<BookStats.AuthorCount> topAuthors = Arrays.asList(
            new BookStats.AuthorCount("Author A", 5L),
            new BookStats.AuthorCount("Author B", 3L),
            new BookStats.AuthorCount("Author C", 1L)
        );
        
        BookStats stats = new BookStats(9L, book, book, topAuthors);
        
        assertEquals(3, stats.getTopAuthors().size());
        assertEquals("Author A", stats.getTopAuthors().get(0).getAuthor());
        assertEquals(5L, stats.getTopAuthors().get(0).getCount());
    }
    
    @Test
    public void testAuthorCount_Construction() {
        BookStats.AuthorCount ac = new BookStats.AuthorCount("Author", 10L);
        
        assertEquals("Author", ac.getAuthor());
        assertEquals(10L, ac.getCount());
    }
    
    @Test
    public void testBookStats_NullBooks() {
        List<BookStats.AuthorCount> topAuthors = new ArrayList<>();
        BookStats stats = new BookStats(0L, null, null, topAuthors);
        
        assertEquals(0L, stats.getTotalCount());
        assertNull(stats.getOldestBook());
        assertNull(stats.getNewestBook());
    }
}
