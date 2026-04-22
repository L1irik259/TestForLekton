package org.example.command;

import org.example.model.Book;
import org.example.service.BookService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ListCommand implements Command {
    
    private final BookService bookService;
    
    public ListCommand(BookService bookService) {
        this.bookService = bookService;
    }
    
    @Override
    public String getName() {
        return "LIST";
    }
    
    @Override
    public String execute(String[] args) {
        String sort = null;
        if (args.length > 0) {
            sort = args[0].trim();
            if (!sort.isEmpty() && !isValidSort(sort)) {
                return "Error: Invalid sort option. Supported: title, author, year";
            }
        }
        
        List<Book> books = bookService.listBooks(sort);
        
        if (books.isEmpty()) {
            return "Library is empty";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Total books: ").append(books.size()).append("\n");
        for (Book book : books) {
            sb.append(book).append("\n");
        }
        return sb.toString().trim();
    }
    
    private boolean isValidSort(String sort) {
        return sort.equalsIgnoreCase("title") || 
               sort.equalsIgnoreCase("author") || 
               sort.equalsIgnoreCase("year");
    }
    
    @Override
    public String getUsage() {
        return "LIST [sort] - sort: title, author, year";
    }
}