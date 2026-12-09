---
name: habit-hooks
description: Use whenever asked to run, set up, or troubleshoot habit-hooks (code smell coaching), or when a project that has `.habit-hooks/config.toml` has changes about to be declared done.
---

# Habit Hooks

[Habit Hooks](https://github.com/habit-hooks/habit-hooks) reports code smells with guidance for fixing each one.

## Run

From the project root:

| Command | Scope |
| --- | --- |
| `habit-hooks` | whatever `[scope]` in the config says; everything by default |
| `habit-hooks --all` | every file |
| `habit-hooks --file PATH` | one file, ignoring snoozes |
| `habit-hooks --branch main` | files changed since leaving the base |
| `habit-hooks --last N` | files changed in the last N commits |
| `habit-hooks --since REF` | files changed since a commit |

Exit 0 is clean, 1 is an enforced finding, 2 means the tool itself failed.

## Act on the output

- Follow each finding's guidance, fixing the cause rather than appeasing the check.
- Never snooze without explicit approval from the user.
- A clean run does not check correctness or design, so have a subagent review the change.

## Set up

Only when asked.

- Run `habit-hooks init`. It writes `.habit-hooks/config.toml` and lists what is missing. Re-run it to diagnose a run that reports nothing.
- A plugin must be both installed and named in `plugins`.
- `uv tool install` replaces the environment, so name every plugin you need in one command.
- On an existing codebase, offer to snooze the backlog: `habit-sensors --all | habit-snooze --snooze`.

## Background

- Problem: running habit-hooks meant searching the install and its README each time.
- Tried: adding this skill, based on `--help` output and the README of v1.5.0.
- Result: not yet known.
