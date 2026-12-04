package com.chrisProjects.lyricsScraper.models;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @param synced the lyrics in LRC format, with lines such as "[00:05.84] Hello, it's me".
 *               Empty if the song has no timestamps, null if they were never fetched.
 */
public record Lyrics(String plain, String synced) {
    private static final Pattern LRC_LINE = Pattern.compile("\\[(\\d+):(\\d+(?:\\.\\d+)?)](.*)");

    /** Returns an empty list if there are no timestamps. */
    public List<SyncedLine> syncedLines(){
        if(synced == null)
            return List.of();
        return synced.lines()
                .map(LRC_LINE::matcher)
                .filter(Matcher::matches)
                .map(line -> new SyncedLine(toMillis(line.group(1), line.group(2)), line.group(3).trim()))
                .toList();
    }

    private static long toMillis(String minutes, String seconds){
        return Long.parseLong(minutes) * 60_000 + Math.round(Double.parseDouble(seconds) * 1000);
    }
}
