package com.greatwebguy.application;

import java.io.IOException;
import java.io.InputStream;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Sends a command to the running MobTime. Both the CLI and the MCP server use this. */
public final class ControlClient {
    static final String NOT_RUNNING = "MobTime is not running";
    private static final int START_WAIT_SECONDS = 30;

    private ControlClient() {}

    /**
     * Runs the command in the running app and returns its result. When MobTime isn't running this says so and changes
     * nothing; the one exception is start-mobtime, which launches it.
     */
    public static String execute(String name, Map<String, String> arguments) throws CommandException {
        if (Commands.find(name).isEmpty()) {
            throw new CommandException("Unknown command: " + name);
        }
        Optional<String> result = send(name, arguments);
        if (result.isPresent()) {
            return result.get();
        }
        if (!name.equals(Commands.START_MOBTIME)) {
            throw new CommandException(NOT_RUNNING);
        }
        return startAndWait();
    }

    private static String startAndWait() throws CommandException {
        AppLauncher.launch();
        for (int i = 0; i < START_WAIT_SECONDS * 4; i++) {
            if (send(Commands.START_MOBTIME, Map.of()).isPresent()) {
                return "MobTime started.";
            }
            sleep(250);
        }
        throw new CommandException("MobTime did not start within " + START_WAIT_SECONDS + " seconds.");
    }

    /** Empty when there is no running MobTime to talk to. */
    private static Optional<String> send(String name, Map<String, String> arguments) throws CommandException {
        Optional<PortFile> portFile = PortFile.read();
        if (portFile.isEmpty()) {
            return Optional.empty();
        }
        try {
            HttpURLConnection connection = (HttpURLConnection)
                    URI.create("http://127.0.0.1:" + portFile.get().port() + "/command/" + name)
                            .toURL()
                            .openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(2000);
            connection.setReadTimeout(40000);
            connection.setDoOutput(true);
            connection.setRequestProperty(
                    ControlServer.TOKEN_HEADER, portFile.get().token());
            connection.getOutputStream().write(form(arguments).getBytes(StandardCharsets.UTF_8));
            int status = connection.getResponseCode();
            if (status == 200) {
                return Optional.of(read(connection.getInputStream()));
            }
            throw new CommandException(read(connection.getErrorStream()));
        } catch (ConnectException stalePortFile) {
            return Optional.empty();
        } catch (IOException e) {
            throw new CommandException("Could not talk to MobTime: " + e.getMessage());
        }
    }

    private static String form(Map<String, String> arguments) {
        return arguments.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "="
                        + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
    }

    private static String read(InputStream stream) throws IOException {
        try (stream) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void sleep(long millis) throws CommandException {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CommandException("Interrupted while waiting for MobTime to start.");
        }
    }
}
