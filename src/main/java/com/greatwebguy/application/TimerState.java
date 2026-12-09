package com.greatwebguy.application;

public enum TimerState {
    STOPPED("stopped"),
    RUNNING("running"),
    PAUSED("paused"),
    TIME_TO_ROTATE("time to rotate");

    private final String label;

    TimerState(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
