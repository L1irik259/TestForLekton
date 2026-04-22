package org.example.repository.repositoryImpl;

import io.tarantool.driver.core.ClusterTarantoolTupleClient;
import org.example.model.Book;
import org.example.repository.BookStatisticsRepository;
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
public class BookStatisticsRepositoryImpl implements BookStatisticsRepository {
    
    private static final Logger logger = LoggerFactory.getLogger(BookStatisticsRepositoryImpl.class);
    
    private final ClusterTarantoolTupleClient client;
    private final String spaceName;
    
    public BookStatisticsRepositoryImpl(@Qualifier("tarantoolClient") ClusterTarantoolTupleClient client,
                                      @Qualifier("tarantoolSpaceName") String spaceName) {
        this.client = client;
        this.spaceName = spaceName;
        logger.info("BookStatisticsRepository initialized with space: {}", spaceName);
    }
    
    @Override
    public long count() {
        Object result = eval("return box.space." + spaceName + ":len()");
        Long value = firstNumber(result);
        return value != null ? value : 0L;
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
    
    @Override
    public Optional<Book> findOldestBook() {
        Object raw = eval("return box.space." + spaceName + ".index.year_idx:min()");

        List<List<?>> rows = toRows(raw, 4);
        if (!rows.isEmpty()) {
            return toBook(rows.get(0));
        }
        return Optional.empty();
    }
    
    @Override
    public Optional<Book> findNewestBook() {
        Object raw = eval("return box.space." + spaceName + ".index.year_idx:max()");

        List<List<?>> rows = toRows(raw, 4);
        if (!rows.isEmpty()) {
            return toBook(rows.get(0));
        }
        return Optional.empty();
    }
    
    @Override
    public List<Object[]> findTopAuthorsByBookCount(int limit) {
        Object raw = eval("""
                local books = box.space.%s:select()
                local author_counts = {}
                for _, book in ipairs(books) do
                    local author = book[3]
                    author_counts[author] = (author_counts[author] or 0) + 1
                end
                local sorted = {}
                for author, count in pairs(author_counts) do
                    table.insert(sorted, {author, count})
                end
                table.sort(sorted, function(a, b) return a[2] > b[2] end)
                return sorted
                """.formatted(spaceName))
            ;

        List<Object[]> topAuthors = new ArrayList<>();
        int count = 0;
        for (List<?> row : toRows(raw, 2)) {
            if (count >= limit) {
                break;
            }
            if (row.size() >= 2) {
                topAuthors.add(new Object[]{row.get(0), row.get(1)});
                count++;
            }
        }
        return topAuthors;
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
