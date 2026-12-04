package com.chrisProjects.lyricsScraper.models;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LyricsTest {

    @Test
    void readsTimeAndTextOfEachLine(){
        Lyrics lyrics = new Lyrics("", "[ar:Test Artist]\n[00:05.84] first line\n[01:02.5]second line\n[03:13.09] ");

        List<SyncedLine> lines = lyrics.syncedLines();

        assertEquals(List.of(
                new SyncedLine(5840, "first line"),
                new SyncedLine(62500, "second line"),
                new SyncedLine(193090, "")), lines);
    }

    @Test
    void hasNoLinesWithoutTimestamps(){
        Lyrics lyrics = new Lyrics("test lyrics", null);

        List<SyncedLine> lines = lyrics.syncedLines();

        assertTrue(lines.isEmpty());
    }
}
