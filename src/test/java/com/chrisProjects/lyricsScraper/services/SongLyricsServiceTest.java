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
    private static SongLyricsService service;

    @BeforeAll
    public static void init(){
        System.setProperty("org.jboss.logging.provider", "");
        service = new SongLyricsService();
    }

    @AfterEach
    void removeTestSongs(){
        SongDaoImpl songDao = new SongDaoImpl();
        songDao.deleteSong(new Song("Test Anti Hero"));
        songDao.deleteSong(new Song("Test Wht Now"));
        songDao.deleteSong(new Song("Hello"));
        new ArtistDaoImpl().deleteArtist(new Artist(TEST_ARTIST));
    }

    @Test
    void getLyricsTest(){
        String artist = "Adele";
        String song = "Hello";

        String lyrics = service.getSongLyrics(artist, song);

        assertNotNull(lyrics);
    }

    @Test
    void createSongTest(){
        String artist = "Bad Bunny";
        String songName = "Yo Perreo Sola";
        String fileName = "yo_perreo_sola.txt";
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
