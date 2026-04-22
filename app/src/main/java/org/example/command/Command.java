package org.example.command;

import java.util.Optional;

public interface Command {
    String getName();
    String execute(String[] args);
    String getUsage();
}