package org.example.command;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * E2E (End-to-End) tests for complete command workflows
 * Tests the full path: User input -> CommandDispatcher -> Command execution
 */
public class CommandWorkflowE2ETest {
    
    private CommandDispatcher dispatcher;
    
    @Mock
    private Command addCommand;
    @Mock
    private Command listCommand;
    @Mock
    private Command findCommand;
    @Mock
    private Command removeCommand;
    @Mock
    private Command statsCommand;
    @Mock
    private ExitCommand exitCommand;
    
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Setup mock commands
        when(addCommand.getName()).thenReturn("ADD");
        when(addCommand.getUsage()).thenReturn("ADD title;author;year");
        when(addCommand.execute(any())).thenReturn("Book added successfully");
        
        when(listCommand.getName()).thenReturn("LIST");
        when(listCommand.getUsage()).thenReturn("LIST [sort]");
        when(listCommand.execute(any())).thenReturn("Total books: 2\n1. Book1\n2. Book2");
        
        when(findCommand.getName()).thenReturn("FIND");
        when(findCommand.getUsage()).thenReturn("FIND query");
        when(findCommand.execute(any())).thenReturn("Found 1 book");
        
        when(removeCommand.getName()).thenReturn("REMOVE");
        when(removeCommand.getUsage()).thenReturn("REMOVE id");
        when(removeCommand.execute(any())).thenReturn("Book removed successfully");
        
        when(statsCommand.getName()).thenReturn("STATS");
        when(statsCommand.getUsage()).thenReturn("STATS");
        when(statsCommand.execute(any())).thenReturn("Statistics: Total 2 books");
        
        when(exitCommand.getName()).thenReturn("EXIT");
        when(exitCommand.isExitRequested()).thenReturn(false);
        
        List<Command> commands = Arrays.asList(
            addCommand, listCommand, findCommand, removeCommand, statsCommand, exitCommand
        );
        dispatcher = new CommandDispatcher(commands, exitCommand);
    }
    
    /**
     * E2E Scenario 1: Complete workflow chain
     * ADD -> LIST -> FIND -> STATS -> REMOVE
     */
    @Test
    public void testE2E_CompleteWorkflow() {
        // Step 1: ADD
        String addResult = dispatcher.dispatch("ADD Book1;Author1;2024");
        assertTrue(addResult.contains("added"));
        verify(addCommand).execute(any());
        
        // Step 2: LIST
        String listResult = dispatcher.dispatch("LIST");
        assertTrue(listResult.contains("Total books"));
        verify(listCommand).execute(any());
        
        // Step 3: FIND
        String findResult = dispatcher.dispatch("FIND Book");
        assertTrue(findResult.contains("Found"));
        verify(findCommand).execute(any());
        
        // Step 4: STATS
        String statsResult = dispatcher.dispatch("STATS");
        assertTrue(statsResult.contains("Statistics"));
        verify(statsCommand).execute(any());
        
        // Step 5: REMOVE
        String removeResult = dispatcher.dispatch("REMOVE 1");
        assertTrue(removeResult.contains("removed"));
        verify(removeCommand).execute(any());
    }
    
    /**
     * E2E Scenario 2: Case insensitive command dispatch
     */
    @Test
    public void testE2E_CaseInsensitive() {
        dispatcher.dispatch("add Book;Author;2024");
        dispatcher.dispatch("ADD Book2;Author2;2025");
        dispatcher.dispatch("Add Book3;Author3;2026");
        
        verify(addCommand, times(3)).execute(any());
    }
    
    /**
     * E2E Scenario 3: Multiple LIST with sort options
     */
    @Test
    public void testE2E_ListWithVariousSorts() {
        dispatcher.dispatch("LIST");
        dispatcher.dispatch("LIST title");
        dispatcher.dispatch("LIST author");
        dispatcher.dispatch("LIST year");
        
        verify(listCommand, times(4)).execute(any());
    }
    
    /**
     * E2E Scenario 4: Error handling - invalid commands
     */
    @Test
    public void testE2E_InvalidCommands() {
        String r1 = dispatcher.dispatch("");
        assertTrue(r1.contains("Error"));
        
        String r2 = dispatcher.dispatch("INVALID");
        assertTrue(r2.contains("Error"));
        
        String r3 = dispatcher.dispatch(null);
        assertTrue(r3.contains("Error"));
    }
    
    /**
     * E2E Scenario 5: Command with wrong argument count
     */
    @Test
    public void testE2E_ArgumentValidation() {
        dispatcher.dispatch("ADD OnlyOneArg");
        dispatcher.dispatch("REMOVE");
        dispatcher.dispatch("FIND");
        
        verify(addCommand).execute(any());
        verify(removeCommand).execute(any());
        verify(findCommand).execute(any());
    }
    
    /**
     * E2E Scenario 6: Rapid sequential commands
     */
    @Test
    public void testE2E_RapidSequence() {
        for (int i = 0; i < 5; i++) {
            dispatcher.dispatch("ADD Book" + i + ";Author" + i + ";" + (2020 + i));
        }
        
        verify(addCommand, times(5)).execute(any());
    }
    
    /**
     * E2E Scenario 7: Help command
     */
    @Test
    public void testE2E_HelpAvailable() {
        String help = dispatcher.getHelp();
        
        assertTrue(help.contains("ADD"));
        assertTrue(help.contains("LIST"));
        assertTrue(help.contains("FIND"));
        assertTrue(help.contains("REMOVE"));
        assertTrue(help.contains("STATS"));
    }
    
    /**
     * E2E Scenario 8: Exit command status
     */
    @Test
    public void testE2E_ExitStatus() {
        when(exitCommand.isExitRequested()).thenReturn(false);
        assertFalse(dispatcher.isExitRequested());
        
        when(exitCommand.isExitRequested()).thenReturn(true);
        assertTrue(dispatcher.isExitRequested());
    }
}
