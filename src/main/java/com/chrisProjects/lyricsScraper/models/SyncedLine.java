package com.chrisProjects.lyricsScraper.models;

/** A line of lyrics and when it starts. The text is empty where the singing pauses. */
public record SyncedLine(long timeMs, String text) { }
