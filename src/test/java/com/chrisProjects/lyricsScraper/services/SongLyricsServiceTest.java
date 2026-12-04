package com.chrisProjects.lyricsScraper.services;

import com.chrisProjects.lyricsScraper.dao.ArtistDaoImpl;
import com.chrisProjects.lyricsScraper.dao.SongDaoImpl;
import com.chrisProjects.lyricsScraper.models.Artist;
import com.chrisProjects.lyricsScraper.models.Lyrics;
import com.chrisProjects.lyricsScraper.models.Song;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class SongLyricsServiceTest {
    private static final String TEST_ARTIST = "Test Title Artist";
    private static final String OTHER_ARTIST = "Test Other Artist";
    private static final LyricsClient NO_LYRICS = (artist, song) -> null;
    private static final Lyrics TEST_LYRICS = new Lyrics("test lyrics", "[00:01.00] test lyrics");
    private static final LyricsClient ONLY_TEST_NEW_SONG = (artist, song) ->
            artist.equals(TEST_ARTIST) && song.equals("Test New Song") ? TEST_LYRICS : null;
    private static final LyricsClient FAILED_REQUEST = (artist, song) -> {
        throw new UncheckedIOException(new IOException("test failure"));
    };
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
        new ArtistDaoImpl().deleteArtist(new Artist(TEST_ARTIST));
        new ArtistDaoImpl().deleteArtist(new Artist(OTHER_ARTIST));
    }

    @Test
    void fetchesAndSavesSongMissingFromDatabase(){
        SongLyricsService fetchingService = new SongLyricsService((artist, song) -> TEST_LYRICS);

        Lyrics fetched = fetchingService.getSongLyrics(TEST_ARTIST, "Test New Song");
        Lyrics saved = service.getSongLyrics(TEST_ARTIST, "Test New Song");

        assertEquals(TEST_LYRICS, fetched);
        assertEquals(TEST_LYRICS, saved);
    }

    @Test
    void addsTimestampsToSongSavedWithoutThem(){
        service.createLyricsRecord(TEST_ARTIST, "Test New Song", new Lyrics("test lyrics", null));
        SongLyricsService fetchingService = new SongLyricsService((artist, song) -> TEST_LYRICS);

        Lyrics fetched = fetchingService.getSongLyrics(TEST_ARTIST, "Test New Song");
        Lyrics saved = service.getSongLyrics(TEST_ARTIST, "Test New Song");

        assertEquals(TEST_LYRICS, fetched);
        assertEquals(TEST_LYRICS, saved);
    }

    @Test
    void replacesOldLyricsWhenAddingTimestamps(){
        service.createLyricsRecord(TEST_ARTIST, "Test New Song", new Lyrics("236 Contributors test lyrics", null));
        SongLyricsService fetchingService = new SongLyricsService((artist, song) -> TEST_LYRICS);

        Lyrics fetched = fetchingService.getSongLyrics(TEST_ARTIST, "Test New Song");
        Lyrics saved = service.getSongLyrics(TEST_ARTIST, "Test New Song");

        assertEquals(TEST_LYRICS, fetched);
        assertEquals(TEST_LYRICS, saved);
    }

    @Test
    void asksOnlyOnceForTimestampsThatDontExist(){
        service.createLyricsRecord(TEST_ARTIST, "Test New Song", new Lyrics("test lyrics", null));
        AtomicInteger requests = new AtomicInteger();
        SongLyricsService countingService = new SongLyricsService((artist, song) -> {
            requests.incrementAndGet();
            return null;
        });

        countingService.getSongLyrics(TEST_ARTIST, "Test New Song");
        Lyrics lyrics = countingService.getSongLyrics(TEST_ARTIST, "Test New Song");

        assertEquals(1, requests.get());
        assertEquals("test lyrics", lyrics.plain());
    }

    @Test
    void triesAgainForTimestampsAfterFailedRequest(){
        service.createLyricsRecord(TEST_ARTIST, "Test New Song", new Lyrics("test lyrics", null));
        SongLyricsService failingService = new SongLyricsService(FAILED_REQUEST);
        SongLyricsService fetchingService = new SongLyricsService((artist, song) -> TEST_LYRICS);

        Lyrics duringFailure = failingService.getSongLyrics(TEST_ARTIST, "Test New Song");
        Lyrics afterFailure = fetchingService.getSongLyrics(TEST_ARTIST, "Test New Song");

        assertEquals(new Lyrics("test lyrics", null), duringFailure);
        assertEquals(TEST_LYRICS, afterFailure);
    }

    @Test
    void returnsNullWhenRequestForNewSongFails(){
        SongLyricsService failingService = new SongLyricsService(FAILED_REQUEST);

        Lyrics lyrics = failingService.getSongLyrics(TEST_ARTIST, "Test New Song");

        assertNull(lyrics);
    }

    @Test
    void doesNotFetchAgainWhenSongHasNoTimestamps(){
        service.createLyricsRecord(TEST_ARTIST, "Test New Song", new Lyrics("test lyrics", ""));
        SongLyricsService fetchingService = new SongLyricsService((artist, song) -> TEST_LYRICS);

        Lyrics lyrics = fetchingService.getSongLyrics(TEST_ARTIST, "Test New Song");

        assertEquals(new Lyrics("test lyrics", ""), lyrics);
    }

    @Test
    void returnsNullWhenClientHasNoLyrics(){
        String song = "Test New Song";

        Lyrics lyrics = service.getSongLyrics(TEST_ARTIST, song);

        assertNull(lyrics);
    }

    @Test
    void fetchesNewSongByArtistAndTitle(){
        SongLyricsService fetchingService = new SongLyricsService(ONLY_TEST_NEW_SONG);

        Lyrics lyrics = fetchingService.getSongLyrics(TEST_ARTIST, "Test New Song");

        assertEquals(TEST_LYRICS, lyrics);
    }

    @Test
    void fetchesMissingTimestampsByArtistAndTitle(){
        service.createLyricsRecord(TEST_ARTIST, "Test New Song", new Lyrics("test lyrics", null));
        SongLyricsService fetchingService = new SongLyricsService(ONLY_TEST_NEW_SONG);

        Lyrics lyrics = fetchingService.getSongLyrics(TEST_ARTIST, "Test New Song");

        assertEquals(TEST_LYRICS, lyrics);
    }

    @Test
    void findsTheRightArtistWhenTitlesMatch(){
        Lyrics otherLyrics = new Lyrics("other lyrics", "[00:02.00] other lyrics");
        service.createLyricsRecord(TEST_ARTIST, "Test New Song", TEST_LYRICS);
        service.createLyricsRecord(OTHER_ARTIST, "Test New Song", otherLyrics);

        Lyrics first = service.getSongLyrics(TEST_ARTIST, "Test New Song");
        Lyrics second = service.getSongLyrics(OTHER_ARTIST, "Test New Song");

        assertEquals(TEST_LYRICS, first);
        assertEquals(otherLyrics, second);
    }

    @Test
    void findsSavedSongWithHyphenInTitle(){
        service.createLyricsRecord(TEST_ARTIST, "Test Anti-Hero", TEST_LYRICS);

        Lyrics lyrics = service.getSongLyrics(TEST_ARTIST, "Test Anti-Hero");

        assertEquals(TEST_LYRICS, lyrics);
    }

    @Test
    void findsSavedSongWithPunctuationInTitle(){
        service.createLyricsRecord(TEST_ARTIST, "Test Wht Now", TEST_LYRICS);

        Lyrics lyrics = service.getSongLyrics(TEST_ARTIST, "Test Wh*t Now?");

        assertEquals(TEST_LYRICS, lyrics);
    }

    @Test
    void ignoresSpotifySuffix(){
        service.createLyricsRecord(TEST_ARTIST, "Test Anti-Hero", TEST_LYRICS);

        Lyrics lyrics = service.getSongLyrics(TEST_ARTIST, "Test Anti-Hero - Remastered 2011");

        assertEquals(TEST_LYRICS, lyrics);
    }
}
