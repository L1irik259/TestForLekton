package org.example.command;

import org.example.exception.BookNotFoundException;
import org.example.model.Book;
import org.example.service.BookService;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RemoveCommand implements Command {
    
    private final BookService bookService;
    
    public RemoveCommand(BookService bookService) {
        this.bookService = bookService;
    }
    
    @Override
    public String getName() {
        return "REMOVE";
    }
    
    @Override
    public String execute(String[] args) {
        if (args.length != 1) {
            return "Error: REMOVE requires 1 argument: <id>";
        }
        
        long id;
        try {
            id = Long.parseLong(args[0].trim());
        } catch (NumberFormatException e) {
            return "Error: ID must be a valid integer";
        }
        
        try {
            Optional<Book> removed = bookService.removeBook(id);
            if (removed.isPresent()) {
                return "Book removed: " + removed.get();
            }
            return "Error: Book with id=" + id + " not found";
        } catch (BookNotFoundException e) {
            return "Error: " + e.getMessage();
        }
    }
    
    @Override
    public String getUsage() {
        return "REMOVE <id>";
    }
}