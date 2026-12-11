package com.greatwebguy.application;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** The registry: every capability of the CLI and the MCP server, defined once. */
public final class Commands {
    static final String START_MOBTIME = "start-mobtime";
    private static final Command.Argument NAME = new Command.Argument("name", "The person's name");
    private static final int MAX_TURN_LENGTH_MINUTES = 20;

    private static final List<Command> ALL = List.of(
            command(
                    START_MOBTIME,
                    "Start MobTime if it is not already running.",
                    (context, arguments) -> "MobTime is already running."),
            command("quit-mobtime", "Quit the running MobTime, closing it cleanly.", (context, arguments) -> {
                context.quit().run();
                return "MobTime is quitting.";
            }),
            command(
                    "status",
                    "Show the time left, timer state, typer, talker, who is next, turn length and whether sound is muted.",
                    (context, arguments) -> status(context)),
            command(
                    "people",
                    "List the people and breaks in the rotation, in order, showing whose turn it is.",
                    (context, arguments) -> people(context.settings())),
            command("start-timer", "Start the timer.", (context, arguments) -> {
                if (context.timer().state() == TimerState.RUNNING) {
                    throw new CommandException("The timer is already running.");
                }
                context.timer().start();
                return timerState(context);
            }),
            command("pause-timer", "Pause the timer.", (context, arguments) -> {
                if (context.timer().state() != TimerState.RUNNING) {
                    throw new CommandException("The timer is not running.");
                }
                context.timer().pause();
                return timerState(context);
            }),
            command("resume-timer", "Resume a paused timer.", (context, arguments) -> {
                if (context.timer().state() != TimerState.PAUSED) {
                    throw new CommandException("The timer is not paused.");
                }
                context.timer().resume();
                return timerState(context);
            }),
            command("stop-timer", "Stop the timer and reset it to the full turn length.", (context, arguments) -> {
                context.timer().stop();
                return timerState(context);
            }),
            command("skip", "Skip to the next person's turn.", (context, arguments) -> {
                context.timer().skip();
                return typerAndTalker(context.settings());
            }),
            command("add-person", "Add a person to the rotation.", List.of(NAME), (context, arguments) -> {
                String name = arguments.get("name").strip();
                context.settings().addUser(name);
                context.settings().storeUsers();
                return "Added " + name + ".";
            }),
            command(
                    "remove-person",
                    "Remove a person or break from the rotation. For a break, use the name break.",
                    List.of(NAME),
                    (context, arguments) -> {
                        Settings settings = context.settings();
                        int index = indexOf(settings, arguments.get("name"));
                        String name = settings.users.get(index).getName();
                        settings.removeUser(index);
                        settings.storeUsers();
                        return "Removed " + name + ".";
                    }),
            command(
                    "add-break",
                    "Add a break to the rotation. A break takes a turn like a person, but is never the talker or next.",
                    (context, arguments) -> {
                        context.settings().addUser("break");
                        context.settings().storeUsers();
                        return "Added a break.";
                    }),
            command(
                    "move-person",
                    "Move a person or break up or down in the order. For a break, use the name break.",
                    List.of(NAME, new Command.Argument("direction", "up or down")),
                    (context, arguments) -> {
                        String direction = arguments.get("direction").strip().toLowerCase(Locale.ROOT);
                        if (!direction.equals("up") && !direction.equals("down")) {
                            throw new CommandException("The direction must be up or down.");
                        }
                        Settings settings = context.settings();
                        int index = indexOf(settings, arguments.get("name"));
                        String name = settings.users.get(index).getName();
                        if (settings.moveUser(index, direction.equals("up")) < 0) {
                            throw new CommandException("There is nowhere to move " + name + ".");
                        }
                        settings.storeUsers();
                        return "Moved " + name + " " + direction + ".";
                    }),
            command(
                    "set-typer",
                    "Choose whose turn it is. The talker follows: the next person after the typer, skipping breaks.",
                    List.of(NAME),
                    (context, arguments) -> {
                        Settings settings = context.settings();
                        settings.setCurrentUser(indexOf(settings, arguments.get("name")));
                        return typerAndTalker(settings);
                    }),
            command(
                    "set-turn-length",
                    "Set the turn length, in minutes (1 to " + MAX_TURN_LENGTH_MINUTES + ").",
                    List.of(new Command.Argument("minutes", "The turn length in minutes")),
                    (context, arguments) -> {
                        int minutes = parseMinutes(arguments.get("minutes"));
                        context.settings().setStartTime(minutes);
                        context.settings().storeTime();
                        return "Turn length: " + minutes + " minutes";
                    }),
            command("mute", "Mute the sound.", (context, arguments) -> {
                context.timer().setMuted(true);
                return "Sound: muted";
            }),
            command("unmute", "Unmute the sound.", (context, arguments) -> {
                context.timer().setMuted(false);
                return "Sound: on";
            }));

    private Commands() {}

    public static List<Command> all() {
        return ALL;
    }

    public static Optional<Command> find(String name) {
        return ALL.stream().filter(command -> command.name().equals(name)).findFirst();
    }

    private static Command command(String name, String description, Command.Handler handler) {
        return command(name, description, List.of(), handler);
    }

    private static Command command(
            String name, String description, List<Command.Argument> arguments, Command.Handler handler) {
        return new Command(name, description, arguments, handler);
    }

    private static String status(CommandContext context) {
        Settings settings = context.settings();
        TimerState state = context.timer().state();
        return String.join(
                "\n",
                "Time left: " + timeLeft(settings, state),
                "Timer: " + state.label(),
                "Typer: " + describe(settings, settings.getTyper()),
                "Talker: " + describe(settings, settings.getTalker()),
                "Next: " + describe(settings, settings.getUpNext()),
                "Turn length: " + settings.getStartTime() + " minutes",
                "Sound: " + (settings.isMuted() ? "muted" : "on"));
    }

    private static String timeLeft(Settings settings, TimerState state) {
        if (state == TimerState.STOPPED || settings.getTime() == null) {
            return String.format("%02d:00", settings.getStartTime());
        }
        return settings.getTime().format(DateTimeFormatter.ofPattern("mm:ss"));
    }

    private static String describe(Settings settings, People person) {
        if (person == null) {
            return "nobody";
        }
        return settings.isBreak(person) ? "break" : person.getName();
    }

    private static String timerState(CommandContext context) {
        return "Timer: " + context.timer().state().label();
    }

    private static String typerAndTalker(Settings settings) {
        return "Typer: " + describe(settings, settings.getTyper()) + "\nTalker: "
                + describe(settings, settings.getTalker());
    }

    private static String people(Settings settings) {
        if (settings.users.isEmpty()) {
            return "Nobody is in the rotation.";
        }
        People typer = settings.getTyper();
        return IntStream.range(0, settings.users.size())
                .mapToObj(i -> {
                    People person = settings.users.get(i);
                    return (i + 1) + ". " + person.getName() + (person.equals(typer) ? " (typer)" : "");
                })
                .collect(Collectors.joining("\n"));
    }

    private static int indexOf(Settings settings, String name) throws CommandException {
        String wanted = name.strip();
        for (int i = 0; i < settings.users.size(); i++) {
            if (settings.users.get(i).getName().equalsIgnoreCase(wanted)) {
                return i;
            }
        }
        throw new CommandException("No one named " + wanted + " is in the rotation.");
    }

    private static int parseMinutes(String text) throws CommandException {
        try {
            int minutes = Integer.parseInt(text.strip());
            if (minutes >= 1 && minutes <= MAX_TURN_LENGTH_MINUTES) {
                return minutes;
            }
        } catch (NumberFormatException e) {
            // reported below
        }
        throw new CommandException(
                "The turn length must be a whole number of minutes from 1 to " + MAX_TURN_LENGTH_MINUTES + ".");
    }

    /** The help the CLI prints, generated from the registry. */
    public static String cliHelp() {
        StringBuilder help = new StringBuilder("Usage: MobTime <command> [arguments]\n\nCommands:\n");
        for (Command command : ALL) {
            help.append("  ")
                    .append(command.usage())
                    .append("\n      ")
                    .append(command.description())
                    .append("\n");
            for (Command.Argument argument : command.arguments()) {
                help.append("      <")
                        .append(argument.name())
                        .append(">: ")
                        .append(argument.description())
                        .append("\n");
            }
        }
        return help.toString();
    }

    /** The tools the MCP server offers, generated from the registry, one JSON object per line. */
    public static String mcpToolList() {
        return ALL.stream()
                .map(command -> {
                    Map<String, Object> tool = new LinkedHashMap<>();
                    tool.put("name", command.name());
                    tool.put("description", command.description());
                    tool.put("inputSchema", inputSchema(command));
                    return toJson(tool);
                })
                .collect(Collectors.joining("\n"));
    }

    /** The JSON schema of a command's arguments, as the MCP tool input schema. */
    public static Map<String, Object> inputSchema(Command command) {
        Map<String, Object> properties = new LinkedHashMap<>();
        for (Command.Argument argument : command.arguments()) {
            Map<String, Object> property = new LinkedHashMap<>();
            property.put("type", "string");
            property.put("description", argument.description());
            properties.put(argument.name(), property);
        }
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        schema.put("properties", properties);
        schema.put(
                "required",
                command.arguments().stream().map(Command.Argument::name).toList());
        return schema;
    }

    private static String toJson(Object value) {
        if (value instanceof Map<?, ?> map) {
            return map.entrySet().stream()
                    .map(e -> toJson(e.getKey()) + ":" + toJson(e.getValue()))
                    .collect(Collectors.joining(",", "{", "}"));
        }
        if (value instanceof List<?> list) {
            return list.stream().map(Commands::toJson).collect(Collectors.joining(",", "[", "]"));
        }
        return "\"" + value.toString().replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
