package com.greatwebguy.application;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;

/**
 * Lets the CLI and the MCP server control the running app. It listens on 127.0.0.1 only, on a free port, and answers
 * <code>POST /command/&lt;name&gt;</code> (arguments as a form-encoded body) when the request carries the token.
 * 200 is the result text; any other status carries the error message as text.
 */
public final class ControlServer {
    static final String TOKEN_HEADER = "X-MobTime-Token";
    private static final String PATH = "/command/";

    /** Runs the work where it is safe to touch the app state. */
    public interface Runner {
        String run(Callable<String> work) throws Exception;
    }

    private final CommandContext context;
    private final Runner runner;
    private final String token = HexFormat.of().formatHex(randomBytes());
    private HttpServer server;

    public ControlServer(CommandContext context, Runner runner) {
        this.context = context;
        this.runner = runner;
    }

    /** Runs the work on the JavaFX thread and waits for it. */
    public static String onFxThread(Callable<String> work) throws Exception {
        if (Platform.isFxApplicationThread()) {
            return work.call();
        }
        FutureTask<String> task = new FutureTask<>(work);
        Platform.runLater(task);
        try {
            return task.get(30, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            if (e.getCause() instanceof Exception cause) {
                throw cause;
            }
            throw e;
        }
    }

    /** Starts listening and publishes the port and token in the port file. */
    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getByAddress(new byte[] {127, 0, 0, 1}), 0), 0);
        server.createContext(PATH, this::handle);
        server.setExecutor(Executors.newCachedThreadPool(runnable -> {
            Thread thread = new Thread(runnable, "mobtime-control");
            thread.setDaemon(true);
            return thread;
        }));
        server.start();
        new PortFile(server.getAddress().getPort(), token).write();
        Runtime.getRuntime().addShutdownHook(new Thread(PortFile::delete));
    }

    public void stop() {
        PortFile.delete();
        if (server != null) {
            server.stop(0);
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String sent = exchange.getRequestHeaders().getFirst(TOKEN_HEADER);
            if (sent == null
                    || !MessageDigest.isEqual(
                            sent.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8))) {
                reply(exchange, 401, "MobTime rejected the control token.");
                return;
            }
            if (!"POST".equals(exchange.getRequestMethod())) {
                reply(exchange, 405, "Use POST.");
                return;
            }
            String name = exchange.getRequestURI().getPath().substring(PATH.length());
            Optional<Command> command = Commands.find(name);
            if (command.isEmpty()) {
                reply(exchange, 404, "Unknown command: " + name);
                return;
            }
            Map<String, String> arguments =
                    parseForm(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            try {
                reply(exchange, 200, runner.run(() -> command.get().execute(context, arguments)));
            } catch (CommandException e) {
                reply(exchange, 400, e.getMessage());
            } catch (Exception e) {
                reply(exchange, 500, "MobTime failed: " + e);
            }
        }
    }

    private static void reply(HttpExchange exchange, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }

    @SuppressWarnings("StringSplitter")
    private static Map<String, String> parseForm(String body) {
        Map<String, String> arguments = new HashMap<>();
        for (String pair : body.split("&")) {
            int equals = pair.indexOf('=');
            if (equals > 0) {
                arguments.put(
                        URLDecoder.decode(pair.substring(0, equals), StandardCharsets.UTF_8),
                        URLDecoder.decode(pair.substring(equals + 1), StandardCharsets.UTF_8));
            }
        }
        return arguments;
    }

    private static byte[] randomBytes() {
        byte[] bytes = new byte[24];
        new SecureRandom().nextBytes(bytes);
        return bytes;
    }
}
