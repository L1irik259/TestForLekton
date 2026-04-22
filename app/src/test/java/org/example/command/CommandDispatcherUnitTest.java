package org.example.command;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CommandDispatcher
 */
public class CommandDispatcherUnitTest {
    
    private CommandDispatcher dispatcher;
    
    @Mock
    private Command mockCommand1;
    @Mock
    private Command mockCommand2;
    @Mock
    private ExitCommand exitCommand;
    
    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        
        when(mockCommand1.getName()).thenReturn("TEST");
        when(mockCommand1.execute(any())).thenReturn("Test result");
        when(mockCommand1.getUsage()).thenReturn("TEST - test command");
        
        when(mockCommand2.getName()).thenReturn("DEMO");
        when(mockCommand2.execute(any())).thenReturn("Demo result");
        when(mockCommand2.getUsage()).thenReturn("DEMO - demo command");
        
        when(exitCommand.getName()).thenReturn("EXIT");
        when(exitCommand.isExitRequested()).thenReturn(false);
        
        List<Command> commands = Arrays.asList(mockCommand1, mockCommand2, exitCommand);
        dispatcher = new CommandDispatcher(commands, exitCommand);
    }
    
    @Test
    public void testDispatch_ValidCommand() {
        String result = dispatcher.dispatch("TEST arg1 arg2");
        
        assertEquals("Test result", result);
        verify(mockCommand1).execute(any());
    }
    
    @Test
    public void testDispatch_CaseInsensitive() {
        dispatcher.dispatch("test arg");
        dispatcher.dispatch("TEST arg");
        dispatcher.dispatch("TeSt arg");
        
        verify(mockCommand1, times(3)).execute(any());
    }
    
    @Test
    public void testDispatch_UnknownCommand() {
        String result = dispatcher.dispatch("UNKNOWN arg");
        
        assertTrue(result.contains("Error"));
        assertTrue(result.contains("Unknown command"));
    }
    
    @Test
    public void testDispatch_EmptyInput() {
        String result = dispatcher.dispatch("");
        
        assertTrue(result.contains("Error"));
        assertTrue(result.contains("Empty"));
    }
    
    @Test
    public void testDispatch_NullInput() {
        String result = dispatcher.dispatch(null);
        
        assertTrue(result.contains("Error"));
    }
    
    @Test
    public void testDispatch_AddCommandWithMultipleArgs() {
        String result = dispatcher.dispatch("TEST arg1;arg2;arg3");
        
        assertEquals("Test result", result);
        verify(mockCommand1).execute(any());
    }
    
    @Test
    public void testGetHelp() {
        String help = dispatcher.getHelp();
        
        assertTrue(help.contains("Available commands"));
        assertTrue(help.contains("TEST"));
        assertTrue(help.contains("DEMO"));
    }
    
    @Test
    public void testIsExitRequested() {
        when(exitCommand.isExitRequested()).thenReturn(false);
        assertFalse(dispatcher.isExitRequested());
        
        when(exitCommand.isExitRequested()).thenReturn(true);
        assertTrue(dispatcher.isExitRequested());
    }
}
