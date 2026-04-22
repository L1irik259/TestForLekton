package org.example.command;

import org.example.exception.DuplicateBookException;
import org.example.model.Book;
import org.example.service.BookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AddCommand implements Command {
    
    private static final Logger logger = LoggerFactory.getLogger(AddCommand.class);
    private final BookService bookService;
    
    public AddCommand(BookService bookService) {
        this.bookService = bookService;
    }
    
    @Override
    public String getName() {
        return "ADD";
    }
    
    @Override
    public String execute(String[] args) {
        if (args.length != 3) {
            return "Error: ADD requires 3 arguments: <title>;<author>;<year>";
        }
        
        String title = args[0].trim();
        String author = args[1].trim();
        String yearStr = args[2].trim();
        
        int year;
        try {
            year = Integer.parseInt(yearStr);
        } catch (NumberFormatException e) {
            return "Error: Year must be a valid integer";
        }
        
        try {
            Book book = bookService.addBook(title, author, year);
            return "Book added: " + book;
        } catch (DuplicateBookException e) {
            return "Error: " + e.getMessage();
        } catch (IllegalArgumentException e) {
            return "Error: " + e.getMessage();
        }
    }
    
    @Override
    public String getUsage() {
        return "ADD <title>;<author>;<year>";
    }
}