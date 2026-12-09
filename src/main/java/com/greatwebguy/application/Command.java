package com.greatwebguy.application;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** One capability, defined once. The CLI and the MCP server are both generated from these. */
public record Command(String name, String description, List<Argument> arguments, Handler handler) {

    /** An argument is always a required string. */
    public record Argument(String name, String description) {}

    @FunctionalInterface
    public interface Handler {
        String run(CommandContext context, Map<String, String> arguments) throws CommandException;
    }

    public String execute(CommandContext context, Map<String, String> given) throws CommandException {
        for (Argument argument : arguments) {
            String value = given.get(argument.name());
            if (value == null || value.isBlank()) {
                throw new CommandException("Missing argument: " + argument.name());
            }
        }
        return handler.run(context, given);
    }

    /** Matches positional values to the argument names, as the CLI receives them. */
    public Map<String, String> argumentsFrom(List<String> values) throws CommandException {
        if (values.size() != arguments.size()) {
            throw new CommandException("Usage: MobTime " + usage());
        }
        Map<String, String> given = new LinkedHashMap<>();
        for (int i = 0; i < values.size(); i++) {
            given.put(arguments.get(i).name(), values.get(i));
        }
        return given;
    }

    /** For example: add-person &lt;name&gt; */
    public String usage() {
        return (name + " " + arguments.stream().map(a -> "<" + a.name() + ">").collect(Collectors.joining(" "))).trim();
    }
}
