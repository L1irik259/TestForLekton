package org.example.command;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class CommandDispatcher {
    
    private static final Logger logger = LoggerFactory.getLogger(CommandDispatcher.class);
    
    private final Map<String, Command> commands = new HashMap<>();
    private final ExitCommand exitCommand;
    
    public CommandDispatcher(List<Command> commandList, ExitCommand exitCommand) {
        this.exitCommand = exitCommand;
        for (Command cmd : commandList) {
            commands.put(cmd.getName().toUpperCase(), cmd);
            logger.info("Registered command: {}", cmd.getName());
        }
    }
    
    public String dispatch(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "Error: Empty command";
        }
        
        String trimmed = input.trim();
        String[] parts = trimmed.split("\\s+", 2);
        String commandName = parts[0].toUpperCase();
        String argsString = parts.length > 1 ? parts[1] : "";
        
        Command command = commands.get(commandName);
        
        if (command == null) {
            return "Error: Unknown command '" + commandName + 
                   "'. Available: ADD, REMOVE, LIST, FIND, STATS, EXIT";
        }
        
        String[] args = parseArgs(commandName, argsString);
        
        return command.execute(args);
    }
    
    private String[] parseArgs(String commandName, String argsString) {
        if (argsString.isEmpty()) {
            return new String[0];
        }
        
        if (commandName.equals("ADD")) {
            return argsString.split(";");
        }
        
        return new String[]{argsString};
    }
    
    public boolean isExitRequested() {
        return exitCommand.isExitRequested();
    }
    
    public String getHelp() {
        StringBuilder sb = new StringBuilder();
        sb.append("Available commands:\n");
        for (Command cmd : commands.values()) {
            sb.append("  ").append(cmd.getUsage()).append("\n");
        }
        return sb.toString().trim();
    }
}