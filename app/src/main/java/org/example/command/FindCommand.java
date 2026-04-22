package org.example.command;

import org.example.model.Book;
import org.example.service.BookService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FindCommand implements Command {
    
    private final BookService bookService;
    
    public FindCommand(BookService bookService) {
        this.bookService = bookService;
    }
    
    @Override
    public String getName() {
        return "FIND";
    }
    
    @Override
    public String execute(String[] args) {
        if (args.length != 1) {
            return "Error: FIND requires 1 argument: <query>";
        }
        
        String query = args[0].trim();
        
        if (query.isEmpty()) {
            return "Error: Query cannot be empty";
        }
        
        List<Book> books = bookService.findBooks(query);
        
        if (books.isEmpty()) {
            return "No books found matching: " + query;
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Found ").append(books.size()).append(" book(s):\n");
        for (Book book : books) {
            sb.append(book).append("\n");
        }
        return sb.toString().trim();
    }
    
    @Override
    public String getUsage() {
        return "FIND <query>";
    }
}