package com.chrisProjects.lyricsScraper.services;

import com.chrisProjects.lyricsScraper.dao.ArtistDaoImpl;
import com.chrisProjects.lyricsScraper.dao.SongDaoImpl;
import com.chrisProjects.lyricsScraper.models.Artist;
import com.chrisProjects.lyricsScraper.models.Song;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.logging.Level;

import static org.junit.jupiter.api.Assertions.*;

class SongLyricsServiceTest {
    private static final String TEST_ARTIST = "Test Title Artist";
    private static final LyricsClient NO_LYRICS = (artist, song) -> null;
    private static SongLyricsService service;

    @BeforeAll
    public static void init(){
        System.setProperty("org.jboss.logging.provider", "");
        service = new SongLyricsService(NO_LYRICS);
    }

    @AfterEach
    void removeTestSongs(){
        SongDaoImpl songDao = new SongDaoImpl();
        songDao.deleteSong(new Song("Test Anti Hero"));
        songDao.deleteSong(new Song("Test Wht Now"));
        songDao.deleteSong(new Song("Test New Song"));
        songDao.deleteSong(new Song("Californication"));
        new ArtistDaoImpl().deleteArtist(new Artist(TEST_ARTIST));
    }

    @Test
    void fetchesAndSavesSongMissingFromDatabase(){
        SongLyricsService fetchingService = new SongLyricsService((artist, song) -> "fetched lyrics");

        String fetched = fetchingService.getSongLyrics(TEST_ARTIST, "Test New Song");
        String saved = service.getSongLyrics(TEST_ARTIST, "Test New Song");

        assertEquals("fetched lyrics", fetched);
        assertEquals("fetched lyrics", saved);
    }

    @Test
    void returnsNullWhenClientHasNoLyrics(){
        String song = "Test New Song";

        String lyrics = service.getSongLyrics(TEST_ARTIST, song);

        assertNull(lyrics);
    }

    @Test
    void createSongTest(){
        String artist = "Red Hot Chilli Peppers";
        String songName = "Californication";
        String fileName = "californication.txt";
        service.createLyricsRecord(artist, songName,fileName);
    }

    @Test
    void findsSavedSongWithHyphenInTitle(){
        service.createLyricsRecord(TEST_ARTIST, "Test Anti-Hero", "test lyrics");

        String lyrics = service.getSongLyrics(TEST_ARTIST, "Test Anti-Hero");

        assertEquals("test lyrics", lyrics);
    }

    @Test
    void findsSavedSongWithPunctuationInTitle(){
        service.createLyricsRecord(TEST_ARTIST, "Test Wht Now", "test lyrics");

        String lyrics = service.getSongLyrics(TEST_ARTIST, "Test Wh*t Now?");

        assertEquals("test lyrics", lyrics);
    }

    @Test
    void ignoresSpotifySuffix(){
        service.createLyricsRecord(TEST_ARTIST, "Test Anti-Hero", "test lyrics");

        String lyrics = service.getSongLyrics(TEST_ARTIST, "Test Anti-Hero - Remastered 2011");

        assertEquals("test lyrics", lyrics);
    }
}
