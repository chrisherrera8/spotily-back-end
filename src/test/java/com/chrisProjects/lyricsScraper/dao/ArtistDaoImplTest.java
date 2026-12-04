package com.chrisProjects.lyricsScraper.dao;

import com.chrisProjects.lyricsScraper.models.Artist;
import com.chrisProjects.lyricsScraper.models.Genre;
import org.checkerframework.common.value.qual.StaticallyExecutable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ArtistDaoImplTest {

    private Artist savedArtist;

    @BeforeEach
    void addArtist(){
        savedArtist = new Artist("Red Hot Chilli Peppers");
        new ArtistDaoImpl().createArtist(savedArtist);
    }

    @AfterEach
    void removeArtist(){
        ArtistDaoImpl dao = new ArtistDaoImpl();
        dao.deleteArtist(new Artist("Red Hot Chilli Peppers"));
        dao.deleteArtist(new Artist("RHCP")); // renamed by updateArtistTest
        dao.deleteArtist(new Artist("The beattles")); // added by createArtistTest
    }

    @Test
    void createArtistTest(){
        String artistName = "The beattles";
        Artist artistTest = new Artist(artistName);
        ArtistDao dao = new ArtistDaoImpl();
        dao.createArtist(artistTest);
        Artist result = dao.getArtistByName(artistName);
        assertNotNull(result);
        assertEquals(artistName, result.getArtistName());
    }

    @Test
    void getAllArtistsTest(){
        ArtistDao dao = new ArtistDaoImpl();

        List<Artist> artists = dao.getAllArtists();

        assertTrue(artists.stream().anyMatch(artist -> artist.getArtistId() == savedArtist.getArtistId()));
    }

    @Test
    void getArtistByNameTest(){
        String artistName = "Beyonce";
        Artist result = new ArtistDaoImpl().getArtistByName(artistName);
        assertEquals(artistName, result.getArtistName());
    }

    @Test
    void getArtistByIdTest(){
        Artist result = new ArtistDaoImpl().getArtistById(savedArtist.getArtistId());
        assertNotNull(result);
        assertEquals("Red Hot Chilli Peppers", result.getArtistName());
    }

    @Test
    void updateArtistTest(){
        ArtistDaoImpl dao = new ArtistDaoImpl();
        Artist update = dao.getArtistById(savedArtist.getArtistId());
        update.setArtistName("RHCP");
        dao.updateArtist(update);
        Artist testResult = dao.getArtistByName("RHCP");
        assertNotNull(testResult);
        assertEquals("RHCP", testResult.getArtistName());
    }


    @Test
    void deleteArtistTest(){
        ArtistDaoImpl dao = new ArtistDaoImpl();
        dao.deleteArtist(new Artist("Red Hot Chilli Peppers"));
        Artist result = dao.getArtistByName("Red Hot Chilli Peppers");
       // System.out.println(result.getArtistName());
        assertNull(result);

    }




}