package com.chrisProjects.lyricsScraper.services;

import com.chrisProjects.lyricsScraper.models.Lyrics;
import org.junit.jupiter.api.Test;

import java.net.http.HttpRequest;

import static org.junit.jupiter.api.Assertions.*;

class LrclibClientTest {

    @Test
    void readsLyricsWithLineBreaks(){
        String json = "{\"trackName\": \"Test Song\", \"instrumental\": false, \"plainLyrics\": \"first line\\nsecond line\", \"syncedLyrics\": \"[00:01.00] first line\\n[00:02.50] second line\"}";

        Lyrics lyrics = LrclibClient.parseLyrics(json);

        assertEquals(new Lyrics("first line\nsecond line", "[00:01.00] first line\n[00:02.50] second line"), lyrics);
    }

    @Test
    void syncedLyricsAreEmptyWhenSongHasNoTimestamps(){
        String json = "{\"trackName\": \"Test Song\", \"plainLyrics\": \"first line\", \"syncedLyrics\": null}";

        Lyrics lyrics = LrclibClient.parseLyrics(json);

        assertEquals(new Lyrics("first line", ""), lyrics);
    }

    @Test
    void returnsNullForInstrumental(){
        String json = "{\"trackName\": \"Test Song\", \"instrumental\": true, \"plainLyrics\": null}";

        Lyrics lyrics = LrclibClient.parseLyrics(json);

        assertNull(lyrics);
    }

    @Test
    void requestNamesTheAppAndEncodesTheSong(){
        String artist = "Test & Artist";
        String song = "What Now?";

        HttpRequest request = LrclibClient.buildRequest(artist, song);

        assertEquals("spotily-back-end/1.0", request.headers().firstValue("User-Agent").orElseThrow());
        assertEquals("artist_name=Test+%26+Artist&track_name=What+Now%3F", request.uri().getRawQuery());
    }
}
