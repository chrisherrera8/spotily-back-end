package com.chrisProjects.lyricsScraper.services;

import com.chrisProjects.lyricsScraper.Utils.Utls;
import com.chrisProjects.lyricsScraper.dao.ArtistDaoImpl;
import com.chrisProjects.lyricsScraper.dao.SongDaoImpl;
import com.chrisProjects.lyricsScraper.models.Artist;
import com.chrisProjects.lyricsScraper.models.Lyrics;
import com.chrisProjects.lyricsScraper.models.Song;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.UncheckedIOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class SongLyricsService {

    private SongDaoImpl songDao;
    private ArtistDaoImpl artistDao;
    private LyricsClient lyricsClient;

    public SongLyricsService(LyricsClient lyricsClient) {
        songDao = new SongDaoImpl();
        artistDao = new ArtistDaoImpl();
        this.lyricsClient = lyricsClient;
    }

    public Lyrics getSongLyrics(String artistName, String songName){
        Lyrics lyrics = null;
        String artistNameFixed = StringUtils.stripAccents( artistName.trim().replace("-", " "));
        songName = StringUtils.stripAccents(songName.trim());
        int indexOfParenthesis = songName.indexOf("(");
        if(indexOfParenthesis>0){
            songName = songName.substring(0, indexOfParenthesis).trim();
        }
        // Spotify suffixes such as "Hello - Remastered"; the spaces keep titles like "Anti-Hero" whole
        int indexOfDash = songName.indexOf(" - ");
        if(indexOfDash>0){
            songName = songName.substring(0, indexOfDash).trim();
        }

        List<Song> songs = songDao.getSongByName(cleanTitle(songName));
        Song songResult = null;
        if(songs != null) {
            for (Song song : songs) {
//                System.out.println(song + "\t" + song.getArtist().getArtistName() + "\t" + artistNameFixed);
                if (song.getArtist().getArtistName().toUpperCase().equals(artistNameFixed.toUpperCase())) {
                    System.out.println("found on database");
                    songResult = song;
                }
            }
        }
        if(songResult!=null){
            if(songResult.getSyncedLyrics() == null)
                addSyncedLyrics(songResult, artistName.trim(), songName);
            return new Lyrics(songResult.getSongLyrics(), songResult.getSyncedLyrics());
        }
        else //database doesnt have the record, get it from the lyrics client
        {
            try {
                lyrics = lyricsClient.fetchLyrics(artistName.trim(), songName);
            } catch (UncheckedIOException e) {
                System.out.println(e.getMessage());
            }
            if(lyrics != null)
                createLyricsRecord(artistNameFixed, songName, lyrics);
        }
        return lyrics;
    }

    /** For songs saved before timestamps were. Replaces the lyrics too, as old ones can include text from Genius. */
    private void addSyncedLyrics(Song song, String artistName, String songName){
        Lyrics fetched;
        try {
            fetched = lyricsClient.fetchLyrics(artistName, songName);
        } catch (UncheckedIOException e) {
            System.out.println(e.getMessage());
            return; // still null, so the next request tries again
        }
        if(fetched == null){
            song.setSyncedLyrics(""); // don't ask again
        } else {
            song.setSongLyrics(fetched.plain());
            song.setSyncedLyrics(fetched.synced());
        }
        songDao.updateSong(song);
    }

    public void createLyricsRecord(String artistName, String songName, Lyrics lyrics){
        System.out.println("saving to db... ");
        Artist artist = artistDao.getArtistByName(artistName.replace("-", " "));
        System.out.println(artist);
        if(artist==null){
            artist = new Artist(artistName.replace("-", " "));
            artistDao.createArtist(artist);
        }
        Song song = new Song(cleanTitle(songName));
        song.setArtist(artist);
        song.setSongLyrics(lyrics.plain());
        song.setSyncedLyrics(lyrics.synced());
        songDao.createSong(song);
    }

    /** The form titles are stored in. Use it for both saving and looking up, or songs won't be found again. */
    static String cleanTitle(String title){
        return title.replace("?", "").replace("*", "").replace("-", " ").trim();
    }

}
