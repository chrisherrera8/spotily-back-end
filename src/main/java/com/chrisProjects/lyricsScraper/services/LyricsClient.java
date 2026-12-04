package com.chrisProjects.lyricsScraper.services;

import com.chrisProjects.lyricsScraper.models.Lyrics;

public interface LyricsClient {

    /** Returns null if there are no lyrics for the song or the request fails. */
    Lyrics fetchLyrics(String artistName, String songName);
}
