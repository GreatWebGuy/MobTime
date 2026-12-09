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
