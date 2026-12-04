package com.chrisProjects.lyricsScraper.services;

import org.junit.jupiter.api.Test;

import java.net.http.HttpRequest;

import static org.junit.jupiter.api.Assertions.*;

class LrclibClientTest {

    @Test
    void readsLyricsWithLineBreaks(){
        String json = "{\"trackName\": \"Test Song\", \"instrumental\": false, \"plainLyrics\": \"first line\\nsecond line\"}";

        String lyrics = LrclibClient.parseLyrics(json);

        assertEquals("first line\nsecond line", lyrics);
    }

    @Test
    void returnsNullForInstrumental(){
        String json = "{\"trackName\": \"Test Song\", \"instrumental\": true, \"plainLyrics\": null}";

        String lyrics = LrclibClient.parseLyrics(json);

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
