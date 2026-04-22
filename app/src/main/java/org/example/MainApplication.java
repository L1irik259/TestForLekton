package org.example;

import org.example.command.CommandDispatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

@SpringBootApplication
public class MainApplication {
    
    private static final Logger logger = LoggerFactory.getLogger(MainApplication.class);
    
    public static void main(String[] args) {
        SpringApplication.run(MainApplication.class, args);
    }
    
    @Bean
    public CommandLineRunner run(CommandDispatcher commandDispatcher) {
        return args -> {
            System.out.println("=== Library Management System ===");
            System.out.println("Connected to Tarantool database");
            System.out.println("Type 'HELP' for available commands");
            System.out.println();
            
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
                while (true) {
                    System.out.print("> ");
                    System.out.flush();
                    
                    String line = reader.readLine();
                    if (line == null) {
                        break;
                    }
                    
                    String trimmed = line.trim();
                    if (trimmed.isEmpty()) {
                        continue;
                    }
                    
                    if (trimmed.equalsIgnoreCase("HELP")) {
                        System.out.println(commandDispatcher.getHelp());
                        continue;
                    }
                    
                    String result = commandDispatcher.dispatch(line);
                    System.out.println(result);
                    
                    if (commandDispatcher.isExitRequested()) {
                        break;
                    }
                }
            } catch (IOException e) {
                logger.error("Error reading input", e);
            }
            
            logger.info("Application exited");
        };
    }
}