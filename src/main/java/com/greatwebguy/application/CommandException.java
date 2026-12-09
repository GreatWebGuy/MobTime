package com.greatwebguy.application;

/** A command that could not be carried out. The message is shown to the person or agent that asked. */
public class CommandException extends Exception {
    private static final long serialVersionUID = 1L;

    public CommandException(String message) {
        super(message);
    }
}
