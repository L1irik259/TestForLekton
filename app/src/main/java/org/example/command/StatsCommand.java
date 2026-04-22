package org.example.command;

import org.example.model.Book;
import org.example.service.BookService;
import org.example.service.BookStats;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StatsCommand implements Command {
    
    private final BookService bookService;
    
    public StatsCommand(BookService bookService) {
        this.bookService = bookService;
    }
    
    @Override
    public String getName() {
        return "STATS";
    }
    
    @Override
    public String execute(String[] args) {
        BookStats stats = bookService.getStats();
        
        StringBuilder sb = new StringBuilder();
        sb.append("Statistics:\n");
        sb.append("  Total books: ").append(stats.getTotalCount()).append("\n");
        
        Book oldest = stats.getOldestBook();
        if (oldest != null) {
            sb.append("  Oldest book: ").append(oldest.getTitle())
              .append(" (").append(oldest.getYear()).append(")\n");
        } else {
            sb.append("  Oldest book: N/A\n");
        }
        
        Book newest = stats.getNewestBook();
        if (newest != null) {
            sb.append("  Newest book: ").append(newest.getTitle())
              .append(" (").append(newest.getYear()).append(")\n");
        } else {
            sb.append("  Newest book: N/A\n");
        }
        
        List<BookStats.AuthorCount> topAuthors = stats.getTopAuthors();
        if (!topAuthors.isEmpty()) {
            sb.append("  Top 3 authors:\n");
            for (int i = 0; i < topAuthors.size(); i++) {
                BookStats.AuthorCount ac = topAuthors.get(i);
                sb.append("    ").append(i + 1).append(". ")
                  .append(ac.getAuthor()).append(" (")
                  .append(ac.getCount()).append(" books)\n");
            }
        } else {
            sb.append("  Top 3 authors: N/A\n");
        }
        
        return sb.toString().trim();
    }
    
    @Override
    public String getUsage() {
        return "STATS";
    }
}