package com.greatwebguy.application;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;
import java.util.Optional;

/**
 * Where a running MobTime says how to reach it: the port it listens on (127.0.0.1 only) and the token a client must
 * send. It lives next to the other settings files, in the home folder, and is deleted when MobTime exits.
 *
 * <p>Two lines: <code>port=51234</code> and <code>token=0123abcd...</code>
 */
public record PortFile(int port, String token) {

    public static Path path() {
        return Path.of(System.getProperty("user.home"), ".mobtime-control");
    }

    public void write() throws IOException {
        Path path = path();
        Files.deleteIfExists(path);
        try {
            Files.createFile(path, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
        } catch (UnsupportedOperationException notPosix) {
            Files.createFile(path);
        }
        Files.writeString(path, "port=" + port + "\ntoken=" + token + "\n", StandardCharsets.UTF_8);
    }

    /** Empty when MobTime has not written it (or it can't be understood). */
    public static Optional<PortFile> read() {
        try {
            List<String> lines = Files.readAllLines(path(), StandardCharsets.UTF_8);
            int port = Integer.parseInt(valueOf(lines, "port"));
            return Optional.of(new PortFile(port, valueOf(lines, "token")));
        } catch (IOException | RuntimeException e) {
            return Optional.empty();
        }
    }

    public static void delete() {
        try {
            Files.deleteIfExists(path());
        } catch (IOException e) {
            // nothing more to do on the way out
        }
    }

    private static String valueOf(List<String> lines, String key) {
        return lines.stream()
                .filter(line -> line.startsWith(key + "="))
                .map(line -> line.substring(key.length() + 1))
                .findFirst()
                .orElseThrow();
    }
}
