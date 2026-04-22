package org.example.config;

import io.tarantool.driver.auth.SimpleTarantoolCredentials;
import io.tarantool.driver.core.ClusterTarantoolTupleClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;
import java.util.List;

@Configuration
public class TarantoolConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(TarantoolConfig.class);
    
    @Value("${tarantool.host:localhost}")
    private String host;
    
    @Value("${tarantool.port:3301}")
    private int port;
    
    @Value("${tarantool.username:guest}")
    private String username;
    
    @Value("${tarantool.password:}")
    private String password;
    
    @Value("${tarantool.space-name:book}")
    private String spaceName;
    
    @Bean
    public ClusterTarantoolTupleClient tarantoolClient() {
        logger.info("Connecting to Tarantool at {}:{}", host, port);
        try {
            ClusterTarantoolTupleClient client = buildAndVerify(username, password);

            logger.info("Connected to Tarantool successfully");
            initializeSpace(client);

            return client;
        } catch (Exception e) {
            logger.error("Failed to connect to Tarantool at {}:{} with user '{}': {}",
                host, port, username, e.getMessage(), e);
            throw new IllegalStateException(
                "Unable to connect to Tarantool at " + host + ":" + port + " using configured credentials",
                e
            );
        }
    }

    private ClusterTarantoolTupleClient buildAndVerify(String user, String pass) {
        ClusterTarantoolTupleClient client = new ClusterTarantoolTupleClient(
            new SimpleTarantoolCredentials(user, pass),
            host,
            port
        );

        client.eval("return 1", Collections.emptyList())
            .join();

        return client;
    }
    
    private void initializeSpace(ClusterTarantoolTupleClient client) {
        Boolean exists = evalSingle(
            client,
            "return box.space." + spaceName + " ~= nil",
            Boolean.class
        );

        if (Boolean.TRUE.equals(exists)) {
            logger.info("Space '{}' already exists, ensuring indexes", spaceName);
        } else {
            logger.info("Creating space '{}' and indexes", spaceName);
        }

        createSpaceAndIndexes(client);
    }
    
    private void createSpaceAndIndexes(ClusterTarantoolTupleClient client) {
        String luaScript = """
            if not box.space.%s then
                box.space.%s = box.schema.space.create('%s', {
                    format = {
                        {'id', 'unsigned'},
                        {'title', 'string'},
                        {'author', 'string'},
                        {'year', 'unsigned'}
                    },
                    if_not_exists = true
                })
            end

            local s = box.space.%s

            s:create_index('primary', {
                parts = {'id'},
                if_not_exists = true
            })

            s:create_index('title_author', {
                parts = {'title', 'author'},
                unique = true,
                if_not_exists = true
            })

            if not s.index.title_idx then
                s:create_index('title_idx', {
                    parts = {'title'},
                    unique = false,
                    if_not_exists = true
                })
            elseif s.index.title_idx.unique then
                s.index.title_idx:drop()
                s:create_index('title_idx', {
                    parts = {'title'},
                    unique = false,
                    if_not_exists = true
                })
            end

            if not s.index.author_idx then
                s:create_index('author_idx', {
                    parts = {'author'},
                    unique = false,
                    if_not_exists = true
                })
            elseif s.index.author_idx.unique then
                s.index.author_idx:drop()
                s:create_index('author_idx', {
                    parts = {'author'},
                    unique = false,
                    if_not_exists = true
                })
            end

            if not s.index.year_idx then
                s:create_index('year_idx', {
                    parts = {'year'},
                    unique = false,
                    if_not_exists = true
                })
            elseif s.index.year_idx.unique then
                s.index.year_idx:drop()
                s:create_index('year_idx', {
                    parts = {'year'},
                    unique = false,
                    if_not_exists = true
                })
            end
            """.formatted(spaceName, spaceName, spaceName, spaceName, spaceName, spaceName, spaceName, spaceName);
        
        client.eval(luaScript, Collections.emptyList()).join();
        
        logger.info("Space '{}' created successfully", spaceName);
    }
    
    @Bean
    public String tarantoolSpaceName() {
        return spaceName;
    }

    private <T> T evalSingle(ClusterTarantoolTupleClient client, String script, Class<T> type) {
        List<?> result = client.eval(script, Collections.emptyList()).join();
        if (result == null || result.isEmpty()) {
            return null;
        }
        Object value = result.get(0);
        if (type.isInstance(value)) {
            return type.cast(value);
        }
        return null;
    }
}