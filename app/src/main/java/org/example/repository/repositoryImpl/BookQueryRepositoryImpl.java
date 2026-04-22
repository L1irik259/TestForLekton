package org.example.repository.repositoryImpl;

import io.tarantool.driver.core.ClusterTarantoolTupleClient;
import org.example.model.Book;
import org.example.repository.BookQueryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class BookQueryRepositoryImpl implements BookQueryRepository {
    
    private static final Logger logger = LoggerFactory.getLogger(BookQueryRepositoryImpl.class);
    
    private final ClusterTarantoolTupleClient client;
    private final String spaceName;
    
    public BookQueryRepositoryImpl(@Qualifier("tarantoolClient") ClusterTarantoolTupleClient client,
                                 @Qualifier("tarantoolSpaceName") String spaceName) {
        this.client = client;
        this.spaceName = spaceName;
        logger.info("BookQueryRepository initialized with space: {}", spaceName);
    }
    
    @Override
    public List<Book> findAll() {
        Object raw = eval("return box.space." + spaceName + ":select{}");
        return toBooks(raw);
    }
    
    @Override
    public Optional<Book> findByTitleAndAuthor(String title, String author) {
        Object raw = eval(
            "local title, author = ...; return box.space." + spaceName + ".index.title_author:select({title, author})",
            title,
            author
        );

        List<List<?>> rows = toRows(raw, 4);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return toBook(rows.get(0));
    }
    
    @Override
    public List<Book> findAllOrderByTitle() {
        Object raw = eval("return box.space." + spaceName + ".index.title_idx:select()");
        return toBooks(raw);
    }
    
    @Override
    public List<Book> findAllOrderByAuthor() {
        Object raw = eval("return box.space." + spaceName + ".index.author_idx:select()");
        return toBooks(raw);
    }
    
    @Override
    public List<Book> findAllOrderByYear() {
        Object raw = eval("return box.space." + spaceName + ".index.year_idx:select()");
        return toBooks(raw);
    }
    
    @Override
    public List<Book> findByTitleContainingIgnoreCase(String titlePart) {
        Object raw = eval("return box.space." + spaceName + ":select(nil, {iterator = 'LE'})");

        List<Book> books = new ArrayList<>();
        String lowerTitle = titlePart.toLowerCase();
        for (List<?> row : toRows(raw, 4)) {
            Optional<Book> bookOpt = toBook(row);
            if (bookOpt.isPresent() && bookOpt.get().getTitle().toLowerCase().contains(lowerTitle)) {
                books.add(bookOpt.get());
            }
        }
        return books;
    }
    
    @Override
    public List<Book> findByAuthorContainingIgnoreCase(String authorPart) {
        Object raw = eval("return box.space." + spaceName + ":select(nil, {iterator = 'LE'})");

        List<Book> books = new ArrayList<>();
        String lowerAuthor = authorPart.toLowerCase();
        for (List<?> row : toRows(raw, 4)) {
            Optional<Book> bookOpt = toBook(row);
            if (bookOpt.isPresent() && bookOpt.get().getAuthor().toLowerCase().contains(lowerAuthor)) {
                books.add(bookOpt.get());
            }
        }
        return books;
    }
    
    @Override
    public List<Book> findByTitleOrAuthorContainingIgnoreCase(String query) {
        String lowerQuery = query.toLowerCase();
        Object raw = eval("return box.space." + spaceName + ":select(nil, {iterator = 'LE'})");

        List<Book> books = new ArrayList<>();
        for (List<?> row : toRows(raw, 4)) {
            Optional<Book> bookOpt = toBook(row);
            if (bookOpt.isPresent()) {
                Book book = bookOpt.get();
                if (book.getTitle().toLowerCase().contains(lowerQuery) ||
                    book.getAuthor().toLowerCase().contains(lowerQuery)) {
                    books.add(book);
                }
            }
        }
        return books;
    }

    private List<Book> toBooks(Object raw) {
        List<Book> books = new ArrayList<>();
        for (List<?> row : toRows(raw, 4)) {
            toBook(row).ifPresent(books::add);
        }
        return books;
    }

    private Optional<Book> toBook(List<?> row) {
        if (row == null || row.size() < 4) {
            return Optional.empty();
        }
        if (!(row.get(0) instanceof Number id) ||
            !(row.get(1) instanceof String title) ||
            !(row.get(2) instanceof String author) ||
            !(row.get(3) instanceof Number year)) {
            return Optional.empty();
        }
        return Optional.of(new Book(id.longValue(), title, author, year.intValue()));
    }

    private List<List<?>> toRows(Object raw, int minRowSize) {
        List<List<?>> rows = new ArrayList<>();
        collectRows(raw, minRowSize, rows);
        return rows;
    }

    private Object eval(String script, Object... args) {
        List<?> raw = args == null || args.length == 0
            ? client.eval(script, Collections.emptyList()).join()
            : client.eval(script, Arrays.asList(args)).join();
        return raw;
    }

    private void collectRows(Object value, int minRowSize, List<List<?>> rows) {
        if (value == null) {
            return;
        }

        if (!(value instanceof List<?> list)) {
            return;
        }

        if (isRowCandidate(list, minRowSize)) {
            rows.add(list);
            return;
        }

        for (Object item : list) {
            collectRows(item, minRowSize, rows);
        }
    }

    private boolean isRowCandidate(List<?> list, int minRowSize) {
        if (list.size() < minRowSize) {
            return false;
        }
        for (Object item : list) {
            if (item instanceof List<?>) {
                return false;
            }
        }
        return true;
    }
}
