package com.greatwebguy.application;

import java.io.IOException;
import java.lang.ProcessBuilder.Redirect;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Starts the MobTime window as a new process, the way this process itself was started. */
final class AppLauncher {
    private static final String MAIN = "com.greatwebguy.application/com.greatwebguy.application.MobTime";

    private AppLauncher() {}

    static void launch() throws CommandException {
        try {
            new ProcessBuilder(command())
                    .redirectOutput(Redirect.DISCARD)
                    .redirectError(Redirect.DISCARD)
                    .start();
        } catch (IOException | RuntimeException e) {
            throw new CommandException("Could not start MobTime: " + e.getMessage());
        }
    }

    static List<String> command() {
        String executable = ProcessHandle.current().info().command().orElseThrow();
        List<String> command = new ArrayList<>(List.of(executable));
        // The installed app's launcher needs no arguments; a plain java process needs to be told what to run.
        if (Path.of(executable)
                .getFileName()
                .toString()
                .toLowerCase(Locale.ROOT)
                .startsWith("java")) {
            String modulePath = System.getProperty("jdk.module.path");
            if (modulePath != null) {
                command.addAll(List.of("-p", modulePath));
            }
            command.addAll(List.of("-m", MAIN));
        }
        return command;
    }
}
