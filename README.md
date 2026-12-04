Spring Boot application used to serve lyrics to a web application where users can listen to their Spotify songs while reading the lyrics.

The application uses Spring Boot and Spring MVC to build a web server that is attached to a Postgres database instance to store lyrics records.
JPA Hibernate was used for the application to communicate with the database and take care of the mappings between Java POJOs and database records.
A single endpoint is exposed to serve lyrics information about a song from a specific artist. The application first tries to fetch any existing records of the information requested. If there is no record of the song, the lyrics are fetched from [LRCLIB](https://lrclib.net/docs) and saved. If LRCLIB doesn't have the song, the endpoint returns 204 with no content.

## Local development

With Docker installed, run:

```sh
docker compose up --build
```

This builds the app, starts Postgres, and creates the tables. The server runs on port 5000:

```sh
curl "http://localhost:5000/songLyrics?artist=Adele&songName=Hello"
```

Run the same command again to pick up code changes. To reset the database, run `docker compose down -v`.

`syncedLyrics` in the response has the time each line starts, in milliseconds. It's empty if LRCLIB has no timestamps for the song:

```json
{"artist": "Adele", "song": "Hello", "lyrics": "Hello, it's me\n...", "syncedLyrics": [{"timeMs": 6220, "text": "Hello, it's me"}, ...]}
```

## Database changes

[Flyway](https://documentation.red-gate.com/flyway) updates the database when the app starts. To change the tables, add a file with the next number to `src/main/resources/db/migration`, such as `V3__add_album.sql`. Don't edit a file that has already run, or the app won't start.
