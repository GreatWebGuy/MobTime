# Microfeature: MCP and CLI

Control a running MobTime from outside the window, both from an AI agent (MCP) and from a terminal (CLI).

They only control a running MobTime, so the running app is the one source of truth.
The one exception is starting MobTime itself. When MobTime isn't running, every other capability says so and changes nothing.

## Principle: parity

Anything you can do through the MCP, you can do through the CLI, and the other way around.
Both offer the same capabilities, with the same names and the same results.

## Capabilities

### App

1. Start MobTime if it isn't already running.
1. Quit the running MobTime, closing it cleanly and removing its port file.

### Status

1. See the status: the time left, the timer state (stopped, running, paused, or time to rotate), the typer, the talker, who is next, the turn length, and whether sound is muted.
1. List the people in the rotation, in order, showing whose turn it is.

### Timer

1. Start the timer.
1. Pause the timer.
1. Resume a paused timer.
1. Stop the timer and reset it to the full turn length.
1. Skip to the next person's turn.

### People and turns

1. Add a person to the rotation.
1. Remove a person from the rotation.
1. Add a break to the rotation. A break takes a turn like a person, but is never the talker or next.
1. Move a person or break up or down in the order.
1. Choose whose turn it is (set the typer). The talker always follows: it is the next person after the typer, skipping breaks, the same as in the window.

### Settings

1. Set the turn length, in minutes.
1. Mute or unmute the sound.

## Out of scope for now

1. Changing the window: showing or hiding it, or switching between the mini and main windows.
1. The per-person scripts that run when a turn changes.

## Implementation

Status: the command registry, the control server and the CLI are built.
The MCP server is deferred until later. The official MCP Java SDK does not work with the jlink image (see "MCP server" below).

### Architecture

1. One command list.
   `Commands` defines every capability once: name, description, arguments and handler.
   The CLI help and the MCP tool list are both generated from it (`Commands.cliHelp()`, `Commands.mcpToolList()`), so they match by construction.
   `CommandRegistryTest` approves both listings and checks that every command is in both.
1. Control server in the app.
   When MobTime starts it runs `ControlServer` (the JDK's `com.sun.net.httpserver`) on 127.0.0.1 only, on a free port.
   It answers `POST /command/<name>` with the arguments form-encoded in the body and the token in the `X-MobTime-Token` header.
   Handlers run on the JavaFX thread (`Platform.runLater`, waiting for the result).
   They use the same `Settings` methods and `TimerControl` methods (implemented by `TimeController`) as the window's buttons.
   The talker rule lives in `Settings.getTalker()`: the next non-break person after the typer.
1. Entry points in the same jar.
   `MobTime` with no arguments opens the window.
   `MobTime <command> [arguments]` runs `Cli`, which reads the port file, sends the command and prints the result.
   It exits with 0 on success, 1 when the command failed (including "MobTime is not running"), and 2 on a usage mistake.
   `start-mobtime` launches the app as a new process when it isn't running.
   Every other command, when the app isn't running, prints "MobTime is not running" and changes nothing.

### Port file

`~/.mobtime-control`, next to the other settings files, readable only by the owner where the platform supports that.
It has two lines:

```
port=51234
token=0123abcd...
```

MobTime writes it on start and deletes it on exit.
A stale file (nothing listening) counts as "not running".

### Running the CLI

```
MobTime help
MobTime start-mobtime
MobTime add-person Ann
MobTime status
```

`MobTime` is the installed launcher (for example `/Applications/MobTime.app/Contents/MacOS/MobTime` on macOS), or `build/install/MobTime/bin/MobTime` after `./gradlew installDist`.

### Commands

`start-mobtime`, `quit-mobtime`, `status`, `people`, `start-timer`, `pause-timer`, `resume-timer`, `stop-timer`, `skip`, `add-person <name>`, `remove-person <name>`, `add-break`, `move-person <name> <direction>`, `set-typer <name>`, `set-turn-length <minutes>`, `mute`, `unmute`.
Names are matched ignoring case, and a break is named `break`.

### MCP server

Deferred until later.
The plan was `MobTime mcp`, an MCP server over stdio with one tool per registry command, each calling `ControlClient.execute` just like the CLI.
It would be registered with a client like this:

```
claude mcp add mobtime -- /Applications/MobTime.app/Contents/MacOS/MobTime mcp
```

The official SDK (`io.modelcontextprotocol.sdk:mcp:2.2.0`) compiles and works with JPMS and `./gradlew run`.
But `./gradlew jpackage` fails, because the SDK brings automatic modules (`mcp-core`, `mcp-json-jackson3`, `reactor-core`) and the jlink plugin cannot merge `reactor-core` (it references `io.micrometer.context` and `reactor.blockhound`).
The options are:

1. Write a small stdio JSON-RPC layer by hand (initialize, tools/list, tools/call), with no dependencies. It is about 150 lines and generated from the same registry.
1. Keep the SDK and configure the jlink plugin's merged module (extra dependencies and `uses` clauses) so `reactor-core` merges. This works around the plugin rather than with it.
1. Ship the MCP server as a separate small jar that is not part of the jlink image.
