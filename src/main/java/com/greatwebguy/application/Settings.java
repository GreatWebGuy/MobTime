package com.greatwebguy.application;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.Collections;
import java.util.Locale;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Settings {
    private static final Logger LOGGER = System.getLogger(Settings.class.getName());

    private static Settings settings = new Settings();
    private int DEFAULT_START = 7;
    private int startTime = DEFAULT_START;
    private LocalTime time;
    private int currentUser = 0;
    private boolean muted = false;
    protected ObservableList<People> users = FXCollections.observableArrayList();
    protected StringProperty userMessage = new SimpleStringProperty("");
    protected StringProperty talkerMessage = new SimpleStringProperty("");
    protected StringProperty upNextMessage = new SimpleStringProperty("");
    protected StringProperty userName = new SimpleStringProperty("MobTime");

    private Settings() {
        //
    }

    public static Settings instance() {
        return settings;
    }

    public void initializeTime() {
        time = LocalTime.of(0, startTime, 0);
    }

    public void setStartTime(int minutes) {
        startTime = minutes;
    }

    public int getStartTime() {
        return startTime;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public boolean isMuted() {
        return muted;
    }

    public int getTimeInSeconds() {
        return new SimpleIntegerProperty(startTime * 60).get() + 1;
    }

    public void setCurrentUser(int index) {
        currentUser = index;
        updateUserDisplay();
    }

    public int getCurrentUser() {
        return users.size() > 0 ? currentUser : -1;
    }

    public int getNextUser() {
        int potentialUser = getCurrentUser() + 1;
        if (potentialUser == 0) {
            return -1;
        }
        return potentialUser >= users.size() ? 0 : potentialUser;
    }

    public void incrementCurrentUser() {
        int nextUser = getNextUser();
        if (nextUser > -1) {
            currentUser = nextUser;
        }
        updateUserDisplay();
    }

    public void updateUserDisplay() {
        displayUserMessage();
        displayNextUserMessage();
    }

    private People getUser(int index) {
        if (users.isEmpty()) {
            return null;
        }
        return users.get(index % users.size());
    }

    public People getTyper() {
        return getUser(getCurrentUser());
    }

    // Talker is the person after the typer; "Next" is the one after the talker.
    // Breaks are not people, so they are skipped.
    public People getTalker() {
        if (users.isEmpty()) {
            return null;
        }
        return nextNonBreak(getCurrentUser() + 1);
    }

    public People getUpNext() {
        People talker = getTalker();
        return talker == null ? null : nextNonBreak(users.indexOf(talker) + 1);
    }

    private void displayNextUserMessage() {
        People talker = getTalker();
        People upNext = getUpNext();
        talkerMessage.set(talker == null ? "" : "Talker: " + talker.getName());
        upNextMessage.set(upNext == null ? "" : "Next: " + upNext.getName());
    }

    public void addUser(String name) {
        if (!name.isBlank()) {
            if (users.size() == 0) {
                setCurrentUser(0);
            }
            users.add(new People(name));
            updateUserDisplay();
        }
    }

    public void removeUser(int index) {
        users.remove(index);
        if (users.size() == 0) {
            setCurrentUser(-1);
        } else if (getCurrentUser() == index) {
            incrementCurrentUser();
        }
        updateUserDisplay();
    }

    /** Moves a user up or down, wrapping around at the ends. Returns the new position, or -1 if nothing moved. */
    public int moveUser(int index, boolean up) {
        int size = users.size();
        if (size <= 1 || index < 0) {
            return -1;
        }
        int newPosition;
        if (up) {
            newPosition = index - 1;
            if (newPosition < 0) {
                Collections.rotate(users, -1);
                newPosition = size - 1;
            } else {
                Collections.swap(users, index, newPosition);
            }
        } else {
            newPosition = index + 1;
            if (newPosition > size - 1) {
                Collections.rotate(users, +1);
                newPosition = 0;
            } else {
                Collections.swap(users, index, newPosition);
            }
        }
        updateUserDisplay();
        return newPosition;
    }

    private People nextNonBreak(int startIndex) {
        for (int i = 0; i < users.size(); i++) {
            People candidate = getUser(startIndex + i);
            if (!isBreak(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    public boolean isBreak(People user) {
        return "break".equalsIgnoreCase(user.getName());
    }

    public File getScript(People user) {
        String script = System.getenv("MOBTIME_SCRIPT");
        return new File(script.replaceAll("\\{name\\}", user.getName().toLowerCase(Locale.ROOT)));
    }

    private void displayUserMessage() {
        People user = getUser(getCurrentUser());
        if (user == null) {
            userMessage.set("");
            userName.set("MobTime");
            return;
        }
        if (isBreak(user)) {
            userMessage.set("Break");
            userName.set("Break");
        } else {
            String name = user.getName();
            userMessage.set("Typer: " + name);
            userName.set(name);
        }
    }

    public void storeUsers() {
        String path = getUserStoragePath();
        try (PrintWriter out = new PrintWriter(path, StandardCharsets.UTF_8)) {
            out.println(Settings.instance().users.stream().map(People::getName).collect(Collectors.joining(",")));
        } catch (IOException e) {
            LOGGER.log(Level.ERROR, "Failed to store users", e);
        }
    }

    public void loadUsers() {
        String path = getUserStoragePath();
        try (BufferedReader brTest = new BufferedReader(new FileReader(path, StandardCharsets.UTF_8))) {
            String users = brTest.readLine();
            // split(",") drops trailing empty strings; blanks are skipped below anyway, so this is intentional.
            @SuppressWarnings("StringSplitter")
            String[] people = users.split(",");
            for (String person : people) {
                if (!person.isBlank()) {
                    Settings.instance().users.add(new People(person));
                }
            }
        } catch (Exception e) {
            System.out.println("No existing users found");
        }
    }

    public void storeTime() {
        String path = getTimeStoragePath();
        try (PrintWriter out = new PrintWriter(path, StandardCharsets.UTF_8)) {
            out.println(Settings.instance().getStartTime());
        } catch (IOException e) {
            LOGGER.log(Level.ERROR, "Failed to store time", e);
        }
    }

    public void loadTime() {
        String path = getTimeStoragePath();
        try (BufferedReader brTime = new BufferedReader(new FileReader(path, StandardCharsets.UTF_8))) {
            String time = brTime.readLine();
            if (!time.isBlank()) {
                Settings.instance().setStartTime(Integer.parseInt(time));
            }
        } catch (Exception e) {
            System.out.println("No existing time");
        }
    }

    public void storeMuteStatus() {
        String path = getMuteStoragePath();
        try (PrintWriter out = new PrintWriter(path, StandardCharsets.UTF_8)) {
            out.println(Settings.instance().muted);
        } catch (IOException e) {
            LOGGER.log(Level.ERROR, "Failed to store mute status", e);
        }
    }

    public void loadMuteStatus() {
        String path = getMuteStoragePath();
        try (BufferedReader brMute = new BufferedReader(new FileReader(path, StandardCharsets.UTF_8))) {
            String mute = brMute.readLine();
            if (!mute.isBlank()) {
                Settings.instance().muted = Boolean.parseBoolean(mute);
            }
        } catch (Exception e) {
            System.out.println("No existing mute status");
        }
    }

    private String getUserStoragePath() {
        String home = System.getProperty("user.home");
        String path = home + File.separator + ".mobtime";
        return path;
    }

    private String getTimeStoragePath() {
        String home = System.getProperty("user.home");
        String path = home + File.separator + ".mobtime-time";
        return path;
    }

    private String getMuteStoragePath() {
        String home = System.getProperty("user.home");
        String path = home + File.separator + ".mobtime-mute";
        return path;
    }

    public void runUserScript() {
        try {
            People user = getUser(getCurrentUser());
            File script = getScript(user);
            if (script.exists()) {
                ProcessBuilder processBuilder = new ProcessBuilder(script.getAbsolutePath());
                processBuilder.start();
            }
        } catch (Exception e) {
            // ignore
        }
    }
}
