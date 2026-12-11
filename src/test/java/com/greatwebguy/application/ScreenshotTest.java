package com.greatwebguy.application;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import org.approvaltests.Approvals;
import org.approvaltests.awt.AwtApprovals;
import org.approvaltests.core.Options;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

// Approved images are macOS renderings; other platforms draw fonts differently.
// The Intel macOS CI runner crashes the test JVM when JavaFX starts, so only Apple Silicon runs these.
@EnabledOnOs(value = OS.MAC, architectures = "aarch64")
public class ScreenshotTest {
    private static final String GREEN = "-fx-background-color:#71B284";
    private static final String YELLOW = "-fx-background-color:#FFBF00";
    private static final String RED = "-fx-background-color:#FF0000";

    @BeforeAll
    public static void startJavaFx() throws Exception {
        // Keep the app from reading the real ~/.mobtime settings.
        System.setProperty(
                "user.home", Files.createTempDirectory("mobtime-test").toString());
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException alreadyStarted) {
            // fine
        }
    }

    @Test
    public void mainWindowRunning() throws Exception {
        verifyMainWindow("04:59", GREEN);
    }

    @Test
    public void mainWindowPaused() throws Exception {
        verifyMainWindow("03:21", YELLOW);
    }

    @Test
    public void mainWindowRotate() throws Exception {
        verifyMainWindow("Rotate", RED);
    }

    @Test
    public void miniWindow() throws Exception {
        verify(
                () -> {
                    setState("04:59", GREEN);
                    return MobTime.createMiniTimerContent(50, 40);
                },
                50,
                40);
    }

    private void verifyMainWindow(String time, String color) throws Exception {
        verify(
                () -> {
                    Parent root = FXMLLoader.load(TimeController.class.getResource("application.fxml"));
                    hideVersionNumber(root);
                    setState(time, color);
                    return root;
                },
                600,
                400);
    }

    private static void setState(String time, String color) {
        Settings settings = Settings.instance();
        settings.users.setAll(new People("Ann"), new People("Bob"), new People("Cat"));
        settings.setCurrentUser(0);
        TimeController.timeMinutes.set(time);
        TimeController.paneColor.set(color);
    }

    // The version label changes every release; keep it out of the picture.
    private static void hideVersionNumber(Parent root) {
        for (Node node : root.lookupAll(".label")) {
            if (node instanceof Label label && label.getText().matches("v\\d.*")) {
                label.setText("vX.Y.Z");
            }
        }
    }

    interface Screen {
        Parent create() throws Exception;
    }

    private static void verify(Screen screen, int width, int height) throws Exception {
        CompletableFuture<BufferedImage> result = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                Parent root = screen.create();
                new Scene(root, width, height);
                root.applyCss();
                root.layout();
                result.complete(toBufferedImage(root.snapshot(null, null)));
            } catch (Throwable t) {
                result.completeExceptionally(t);
            }
        });
        AwtApprovals.verify(result.get(30, TimeUnit.SECONDS), Approvals.NAMES.asOsSpecificTest(new Options()));
    }

    private static BufferedImage toBufferedImage(WritableImage image) {
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        int[] pixels = new int[width * height];
        image.getPixelReader().getPixels(0, 0, width, height, PixelFormat.getIntArgbInstance(), pixels, 0, width);
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        result.setRGB(0, 0, width, height, pixels, 0, width);
        return result;
    }
}
