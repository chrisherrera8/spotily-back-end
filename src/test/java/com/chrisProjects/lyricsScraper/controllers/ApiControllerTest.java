package com.chrisProjects.lyricsScraper.controllers;

import com.chrisProjects.lyricsScraper.models.Lyrics;
import com.chrisProjects.lyricsScraper.services.SongLyricsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ApiController.class)
class ApiControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private SongLyricsService lyricsService;

    @Test
    void sendsLyricsWithTimestamps() throws Exception {
        when(lyricsService.getSongLyrics("Test Artist", "Test Song"))
                .thenReturn(new Lyrics("first line", "[00:01.50] first line"));

        ResultActions response = mvc.perform(get("/songLyrics?artist=Test Artist&songName=Test Song"));

        response.andExpect(status().isOk()).andExpect(content().json("""
                {
                  "artist": "Test Artist",
                  "song": "Test Song",
                  "lyrics": "first line",
                  "syncedLyrics": [{"timeMs": 1500, "text": "first line"}]
                }
                """, JsonCompareMode.STRICT));
    }

    @Test
    void sendsEmptyListWhenSongHasNoTimestamps() throws Exception {
        when(lyricsService.getSongLyrics("Test Artist", "Test Song")).thenReturn(new Lyrics("first line", ""));

        ResultActions response = mvc.perform(get("/songLyrics?artist=Test Artist&songName=Test Song"));

        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.lyrics").value("first line"))
                .andExpect(jsonPath("$.syncedLyrics").isArray())
                .andExpect(jsonPath("$.syncedLyrics").isEmpty());
    }

    @Test
    void sendsNoContentWhenThereAreNoLyrics() throws Exception {
        when(lyricsService.getSongLyrics("Test Artist", "Test Song")).thenReturn(null);

        ResultActions response = mvc.perform(get("/songLyrics?artist=Test Artist&songName=Test Song"));

        response.andExpect(status().isNoContent());
    }
}
