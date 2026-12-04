package com.chrisProjects.lyricsScraper.services;

import com.chrisProjects.lyricsScraper.models.Lyrics;

public interface LyricsClient {

    /**
     * Returns null if there are no lyrics for the song.
     *
     * @throws java.io.UncheckedIOException if the request fails, so the song may still have lyrics
     */
    Lyrics fetchLyrics(String artistName, String songName);
}
