package com.greatwebguy.application;

import java.io.PrintStream;
import java.util.List;
import java.util.Optional;

/** <code>MobTime &lt;command&gt; [arguments]</code>: sends the command to the running MobTime and prints the result. */
public final class Cli {
    public static final int OK = 0;
    public static final int FAILED = 1;
    public static final int USAGE = 2;

    private Cli() {}

    public static int run(List<String> args, PrintStream out, PrintStream err) {
        String name = args.get(0);
        if (List.of("help", "--help", "-h").contains(name)) {
            out.print(Commands.cliHelp());
            return OK;
        }
        Optional<Command> command = Commands.find(name);
        if (command.isEmpty()) {
            err.println("Unknown command: " + name + ". Run MobTime help to see the commands.");
            return USAGE;
        }
        try {
            out.println(ControlClient.execute(name, command.get().argumentsFrom(args.subList(1, args.size()))));
            return OK;
        } catch (CommandException e) {
            err.println(e.getMessage());
            return e.getMessage().startsWith("Usage:") ? USAGE : FAILED;
        }
    }
}
