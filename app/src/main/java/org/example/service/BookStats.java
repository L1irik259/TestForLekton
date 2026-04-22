package org.example.service;

import org.example.model.Book;

import java.util.List;

public class BookStats {
    private long totalCount;
    private Book oldestBook;
    private Book newestBook;
    private List<AuthorCount> topAuthors;
    
    public BookStats(long totalCount, Book oldestBook, Book newestBook, List<AuthorCount> topAuthors) {
        this.totalCount = totalCount;
        this.oldestBook = oldestBook;
        this.newestBook = newestBook;
        this.topAuthors = topAuthors;
    }
    
    public long getTotalCount() {
        return totalCount;
    }
    
    public Book getOldestBook() {
        return oldestBook;
    }
    
    public Book getNewestBook() {
        return newestBook;
    }
    
    public List<AuthorCount> getTopAuthors() {
        return topAuthors;
    }
    
    public static class AuthorCount {
        private String author;
        private long count;
        
        public AuthorCount(String author, long count) {
            this.author = author;
            this.count = count;
        }
        
        public String getAuthor() {
            return author;
        }
        
        public long getCount() {
            return count;
        }
    }
}