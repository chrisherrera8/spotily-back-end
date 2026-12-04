package com.chrisProjects.lyricsScraper.services;

public interface LyricsClient {

    /** Returns null if there are no lyrics for the song or the request fails. */
    String fetchLyrics(String artistName, String songName);
}
