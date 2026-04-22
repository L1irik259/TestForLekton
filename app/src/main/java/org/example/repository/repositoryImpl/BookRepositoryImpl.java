package org.example.repository.repositoryImpl;

import io.tarantool.driver.core.ClusterTarantoolTupleClient;
import org.example.model.Book;
import org.example.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class BookRepositoryImpl implements BookRepository {
    
    private static final Logger logger = LoggerFactory.getLogger(BookRepositoryImpl.class);
    
    private final ClusterTarantoolTupleClient client;
    private final String spaceName;
    
    public BookRepositoryImpl(@Qualifier("tarantoolClient") ClusterTarantoolTupleClient client,
                            @Qualifier("tarantoolSpaceName") String spaceName) {
        this.client = client;
        this.spaceName = spaceName;
        logger.info("BookRepository initialized with space: {}", spaceName);
    }
    
    @Override
    public Book save(Book book) {
        Object raw = eval(
            """
            local title, author, year = ...
            local t = box.space.%s.index.primary:max()
            local next_id = (t and t[1] or 0) + 1
            return box.space.%s:insert{next_id, title, author, year}
            """.formatted(spaceName, spaceName),
            book.getTitle(),
            book.getAuthor(),
            book.getYear()
        );

        List<List<?>> rows = toRows(raw, 4);
        if (rows.isEmpty()) {
            throw new IllegalStateException("Tarantool returned empty result for inserted book");
        }

        Book savedBook = toBook(rows.get(0))
            .orElseThrow(() -> new IllegalStateException("Failed to parse inserted book from Tarantool response"));

        logger.info("Saved book: {}", savedBook);
        return savedBook;
    }
    
    @Override
    public Optional<Book> findById(long id) {
        Object raw = eval("local id = ...; return box.space." + spaceName + ":select{id}", id);
        List<List<?>> rows = toRows(raw, 4);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return toBook(rows.get(0));
    }
    
    @Override
    public void deleteById(long id) {
        eval("local id = ...; return box.space." + spaceName + ":delete{id}", id);
        logger.info("Deleted book with id: {}", id);
    }
    
    @Override
    public boolean existsByTitleAndAuthor(String title, String author) {
        Object raw = eval(
            "local title, author = ...; return box.space." + spaceName + ".index.title_author:select({title, author})",
            title,
            author
        );
        List<List<?>> rows = toRows(raw, 4);
        return !rows.isEmpty();
    }
    
    @Override
    public Long getMaxId() {
        Object raw = eval("local t = box.space." + spaceName + ".index.primary:max(); if t == nil then return 0 end; return t[1]");
        Long value = firstNumber(raw);
        return value != null ? value : 0L;
    }
    
    @Override
    public Long getNextId() {
        Long maxId = getMaxId();
        return maxId + 1;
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
        java.util.List<List<?>> rows = new java.util.ArrayList<>();
        collectRows(raw, minRowSize, rows);
        return rows;
    }

    protected Object eval(String script, Object... args) {
        List<?> raw = args == null || args.length == 0
            ? client.eval(script, Collections.emptyList()).join()
            : client.eval(script, Arrays.asList(args)).join();
        return raw;
    }

    private Long firstNumber(Object raw) {
        if (raw instanceof Number number) {
            return number.longValue();
        }
        if (raw instanceof List<?> list) {
            for (Object item : list) {
                Long nested = firstNumber(item);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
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
