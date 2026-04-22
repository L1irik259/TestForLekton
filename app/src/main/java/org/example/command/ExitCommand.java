package org.example.command;

import org.springframework.stereotype.Component;

@Component
public class ExitCommand implements Command {
    
    private boolean exitRequested = false;
    
    @Override
    public String getName() {
        return "EXIT";
    }
    
    @Override
    public String execute(String[] args) {
        exitRequested = true;
        return "Goodbye!";
    }
    
    public boolean isExitRequested() {
        return exitRequested;
    }
    
    @Override
    public String getUsage() {
        return "EXIT";
    }
}