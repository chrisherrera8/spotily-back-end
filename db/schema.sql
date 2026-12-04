CREATE TABLE genres (
    genre_id   SERIAL PRIMARY KEY,
    genre_name TEXT
);

CREATE TABLE artists (
    artist_id   SERIAL PRIMARY KEY,
    artist_name TEXT,
    genre       INTEGER REFERENCES genres (genre_id)
);

CREATE TABLE songs (
    song_id       SERIAL PRIMARY KEY,
    song_name     TEXT,
    posted        TIMESTAMP,
    artist        INTEGER REFERENCES artists (artist_id),
    song_lyrics   TEXT,
    synced_lyrics TEXT
);
