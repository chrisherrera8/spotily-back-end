package com.chrisProjects.lyricsScraper.models;

import java.util.List;

public class SongLyricsResponse {
    private String artist;
    private String song;
    private String lyrics;
    private List<SyncedLine> syncedLyrics;

    public SongLyricsResponse(String artist, String song, String lyrics, List<SyncedLine> syncedLyrics) {
        this.artist = artist;
        this.song = song;
        this.lyrics = lyrics;
        this.syncedLyrics = syncedLyrics;
    }


    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getSong() {
        return song;
    }

    public void setSong(String song) {
        this.song = song;
    }

    public String getLyrics() {
        return lyrics;
    }

    public void setLyrics(String lyrics) {
        this.lyrics = lyrics;
    }

    public List<SyncedLine> getSyncedLyrics() {
        return syncedLyrics;
    }

    public void setSyncedLyrics(List<SyncedLine> syncedLyrics) {
        this.syncedLyrics = syncedLyrics;
    }
}
