package com.greatwebguy.application;

import java.nio.file.Files;
import java.nio.file.Path;
import org.approvaltests.Approvals;
import org.approvaltests.core.Options;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CommandsTest {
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
    public void buildARotation() {
        Approvals.verify(app.transcript(
                "status",
                "people",
                "add-person Ann",
                "add-person Bob",
                "add-break",
                "add-person Cat",
                "people",
                "status"));
    }

    @Test
    public void talkerFollowsTyperAndSkipsBreaks() {
        Approvals.verify(app.transcript(
                "add-person Ann",
                "add-person Bob",
                "add-break",
                "add-person Cat",
                "set-typer Bob",
                "set-typer cat",
                "skip",
                "skip",
                "set-typer break"));
    }

    @Test
    public void movePeopleAndRemoveThem() {
        Approvals.verify(app.transcript(
                "add-person Ann",
                "add-person Bob",
                "add-person Cat",
                "move-person Cat up",
                "people",
                "move-person Cat down",
                "move-person Ann up",
                "people",
                "remove-person Bob",
                "people",
                "remove-person Ann",
                "remove-person Cat",
                "people"));
    }

    @Test
    public void timerCommands() {
        Approvals.verify(app.transcript(
                "pause-timer",
                "resume-timer",
                "start-timer",
                "start-timer",
                "pause-timer",
                "status",
                "resume-timer",
                "stop-timer",
                "start-timer",
                "skip"));
    }

    @Test
    public void settings() {
        Approvals.verify(app.transcript(
                "set-turn-length 10", "mute", "status", "unmute", "set-turn-length 21", "set-turn-length soon"));
    }

    @Test
    public void mistakesAreReportedAndChangeNothing() {
        Approvals.verify(app.transcript(
                "add-person Ann",
                "remove-person Zed",
                "set-typer Zed",
                "move-person Ann sideways",
                "move-person Ann up",
                "add-person",
                "people"));
    }

    @Test
    public void startMobtimeWhenItIsAlreadyRunning() {
        Approvals.verify(app.run("start-mobtime"), new Options().inline("MobTime is already running."));
    }

    @Test
    public void quitAsksTheAppToQuit() {
        Approvals.verify(app.run("quit-mobtime") + " " + app.quits, new Options().inline("MobTime is quitting. 1"));
    }

    @Test
    public void changesToThePeopleAreSaved() throws Exception {
        app.run("add-person Ann");
        app.run("add-break");
        Path saved = app.home.resolve(".mobtime");
        Approvals.verify(Files.readString(saved), new Options().inline("Ann,break\n"));
    }
}
