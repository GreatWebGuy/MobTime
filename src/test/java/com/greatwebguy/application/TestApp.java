package com.greatwebguy.application;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/**
 * The app without a window: the real Settings and the real command handlers, a fake timer, and a throwaway home
 * folder so nothing touches the person's real settings files.
 */
final class TestApp implements AutoCloseable {
    int quits;
    final FakeTimer timer = new FakeTimer();
    final CommandContext context = new CommandContext(Settings.instance(), timer, () -> quits++);
    final Path home;
    private final String originalHome = System.getProperty("user.home");

    TestApp() {
        try {
            home = Files.createTempDirectory("mobtime-test");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        System.setProperty("user.home", home.toString());
        resetSettings();
    }

    /** Runs each line like the CLI would receive it (command, then arguments) and shows what came back. */
    String transcript(String... lines) {
        StringBuilder out = new StringBuilder();
        for (String line : lines) {
            out.append("> ").append(line).append("\n").append(run(line)).append("\n\n");
        }
        return out.toString();
    }

    String run(String line) {
        List<String> words = Arrays.asList(line.split(" "));
        Command command = Commands.find(words.get(0)).orElseThrow();
        try {
            return command.execute(context, command.argumentsFrom(words.subList(1, words.size())));
        } catch (CommandException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @Override
    public void close() {
        System.setProperty("user.home", originalHome);
        resetSettings();
    }

    private static void resetSettings() {
        Settings settings = Settings.instance();
        settings.users.clear();
        settings.setStartTime(7);
        settings.setMuted(false);
        settings.setTime(null);
        settings.setCurrentUser(0);
    }

    /** A timer that only remembers its state, since the real one needs the window. */
    static final class FakeTimer implements TimerControl {
        private TimerState state = TimerState.STOPPED;

        @Override
        public TimerState state() {
            return state;
        }

        @Override
        public void start() {
            state = TimerState.RUNNING;
        }

        @Override
        public void pause() {
            state = TimerState.PAUSED;
        }

        @Override
        public void resume() {
            state = TimerState.RUNNING;
        }

        @Override
        public void stop() {
            state = TimerState.STOPPED;
        }

        @Override
        public void skip() {
            // Like the window's skip button: the next person's turn, with the timer reset.
            Settings.instance().incrementCurrentUser();
            state = TimerState.STOPPED;
        }

        @Override
        public void setMuted(boolean muted) {
            Settings.instance().setMuted(muted);
        }
    }
}
