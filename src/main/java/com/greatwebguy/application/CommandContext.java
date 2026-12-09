package com.greatwebguy.application;

/** The app state that commands work on. */
public record CommandContext(Settings settings, TimerControl timer) {}
