package com.greatwebguy.application;

/** The app state that commands work on, and how to quit the app. */
public record CommandContext(Settings settings, TimerControl timer, Runnable quit) {}
