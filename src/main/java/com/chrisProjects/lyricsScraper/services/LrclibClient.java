package com.chrisProjects.lyricsScraper.services;

import com.chrisProjects.lyricsScraper.models.Lyrics;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Fetches lyrics from <a href="https://lrclib.net/docs">LRCLIB</a>. */
@Component
public class LrclibClient implements LyricsClient {
    private static final String URL = "https://lrclib.net/api/get";
    // LRCLIB allows more requests from clients that name their application
    private static final String USER_AGENT = "spotily-back-end/1.0";
    private static final JsonMapper JSON = new JsonMapper();

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    @Override
    public Lyrics fetchLyrics(String artistName, String songName){
        try {
            HttpResponse<String> response = http.send(buildRequest(artistName, songName), HttpResponse.BodyHandlers.ofString());
            return readResponse(response.statusCode(), response.body());
        } catch (IOException | JacksonException e) {
            throw requestFailed(artistName, songName, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw requestFailed(artistName, songName, e);
        }
    }

    /** Returns null if LRCLIB doesn't have the song. */
    static Lyrics readResponse(int status, String body) throws IOException {
        if(status == 404)
            return null;
        if(status != 200)
            throw new IOException("LRCLIB returned " + status);
        return parseLyrics(body);
    }

    private static UncheckedIOException requestFailed(String artistName, String songName, Exception cause){
        return new UncheckedIOException(new IOException("LRCLIB request failed for " + artistName + " - " + songName + ": " + cause, cause));
    }

    static HttpRequest buildRequest(String artistName, String songName){
        String query = "?artist_name=" + encode(artistName) + "&track_name=" + encode(songName);
        return HttpRequest.newBuilder(URI.create(URL + query))
                .header("User-Agent", USER_AGENT)
                .timeout(Duration.ofSeconds(15))
                .build();
    }

    /** Returns null for instrumentals, which have no lyrics. */
    static Lyrics parseLyrics(String json){
        JsonNode song = JSON.readTree(json);
        String plain = song.path("plainLyrics").stringValue("");
        String synced = song.path("syncedLyrics").stringValue("");
        return plain.isBlank() ? null : new Lyrics(plain, synced);
    }

    private static String encode(String value){
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
