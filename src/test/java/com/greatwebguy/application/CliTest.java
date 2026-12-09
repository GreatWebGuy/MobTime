package com.greatwebguy.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import org.approvaltests.Approvals;
import org.approvaltests.core.Options;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The CLI from the outside: arguments in, text and exit code out. */
public class CliTest {
    private TestApp app;

    @BeforeEach
    public void startApp() {
        app = new TestApp();
    }

    @AfterEach
    public void closeApp() {
        app.close();
    }

    @Test
    public void whenMobTimeIsNotRunningEveryCommandSaysSoAndChangesNothing() {
        for (Command command : Commands.all()) {
            if (command.name().equals(Commands.START_MOBTIME)) {
                continue; // the one command that launches MobTime instead
            }
            String[] args = new String[1 + command.arguments().size()];
            Arrays.fill(args, "Ann");
            args[0] = command.name();
            assertEquals("exit 1\nMobTime is not running\n", cli(args), command.name());
        }
        assertEquals(0, app.context.settings().users.size());
    }

    @Test
    public void aStalePortFileCountsAsNotRunning() throws Exception {
        new PortFile(1, "stale").write(); // nothing listens on port 1
        Approvals.verify(cli("status"), new Options().inline("exit 1\nMobTime is not running\n"));
    }

    @Test
    public void helpListsTheRegistry() {
        assertEquals("exit 0\n" + Commands.cliHelp(), cli("help"));
    }

    @Test
    public void unknownCommand() {
        Approvals.verify(
                cli("dance"),
                new Options().inline("exit 2\nUnknown command: dance. Run MobTime help to see the commands.\n"));
    }

    @Test
    public void wrongNumberOfArguments() {
        Approvals.verify(cli("add-person"), new Options().inline("exit 2\nUsage: MobTime add-person <name>\n"));
    }

    static String cli(String... args) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        int exitCode = Cli.run(
                List.of(args),
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8));
        String output = out.toString(StandardCharsets.UTF_8) + err.toString(StandardCharsets.UTF_8);
        return "exit " + exitCode + "\n" + output.replace("\r\n", "\n"); // println writes \r\n on Windows
    }
}
