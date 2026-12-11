package com.greatwebguy.application;

/** What can be done to the timer: the same things the window's buttons do. */
public interface TimerControl {
    TimerState state();

    void start();

    void pause();

    void resume();

    void stop();

    void skip();

    void setMuted(boolean muted);
}
