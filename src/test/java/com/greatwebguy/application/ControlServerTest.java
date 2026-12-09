package com.greatwebguy.application;

import static com.greatwebguy.application.CliTest.cli;

import org.approvaltests.Approvals;
import org.approvaltests.core.Options;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * CLI to control server to command handler to app state, over real HTTP on 127.0.0.1. Only the JavaFX thread hand-off
 * and the real window's timer are left out, since they need a display: the handlers run on the calling thread here and
 * the timer is a fake.
 */
public class ControlServerTest {
    private TestApp app;
    private ControlServer server;

    @BeforeEach
    public void startAppAndServer() throws Exception {
        app = new TestApp();
        server = new ControlServer(app.context, work -> work.call());
        server.start();
    }

    @AfterEach
    public void stopServerAndApp() {
        server.stop();
        app.close();
    }

    @Test
    public void aSessionFromTheCommandLine() {
        StringBuilder session = new StringBuilder();
        for (String line : new String[] {
            "add-person Ann",
            "add-person Bob",
            "add-break",
            "add-person Cat",
            "set-typer Bob",
            "start-timer",
            "pause-timer",
            "status",
            "people",
            "remove-person Zed",
            "move-person Cat up",
            "people"
        }) {
            session.append("> MobTime ")
                    .append(line)
                    .append("\n")
                    .append(cli(line.split(" ")))
                    .append("\n");
        }
        Approvals.verify(session.toString());
    }

    @Test
    public void theAppReallyChanged() {
        cli("add-person", "Ann Lee");
        Approvals.verify(app.context.settings().users.toString(), new Options().inline("[Ann Lee]"));
    }

    @Test
    public void theServerHandsOutNothingWithoutTheToken() throws Exception {
        PortFile real = PortFile.read().orElseThrow();
        new PortFile(real.port(), "not-the-token").write();
        Approvals.verify(cli("status"), new Options().inline("exit 1\nMobTime rejected the control token.\n"));
    }

    @Test
    public void thePortFileIsGoneOnceTheServerStops() {
        server.stop();
        Approvals.verify(String.valueOf(PortFile.read().isPresent()), new Options().inline("false"));
    }

    @Test
    public void thePortFileHoldsAPortAndAToken() {
        PortFile file = PortFile.read().orElseThrow();
        Approvals.verify((file.port() > 0) + " " + (file.token().length() >= 32), new Options().inline("true true"));
    }
}
