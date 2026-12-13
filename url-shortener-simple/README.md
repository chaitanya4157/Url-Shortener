# URL Shortener (Java)

A URL shortener built with **core Java only**. No frameworks, no build tools, no downloads.
Paste a long link, get a short one, and track how many times it was clicked.

## Features
- Shorten any valid `http`/`https` URL into a 6-character code
- Same URL always returns the same short code
- HTTP 302 redirect with click counting
- Stats endpoint for each link
- Links are saved to a file, so they survive restarts
- Simple web page + JSON REST API
- Unit tests

## Tech
Java 17+, built-in `com.sun.net.httpserver`, file-based storage

## Design (OOP, layered)
```
Router (web)  ->  UrlService (business logic)  ->  UrlRepository (interface)
                                                        ^
                                     FileUrlRepository  /  InMemoryUrlRepository (tests)
```
- **Abstraction / polymorphism:** the service depends on the `UrlRepository` interface, so storage can be swapped (file today, SQL database later).
- **Encapsulation:** `ShortUrl` is an immutable record.
- **Custom exceptions:** `InvalidUrlException` -> HTTP 400, `UrlNotFoundException` -> HTTP 404.

## Run (Windows)
Requires JDK 17+ (`javac -version` must work).
```
.\run.bat
```
Open http://localhost:8080

## Run tests
```
.\run-tests.bat
```

## Run (Mac / Linux)
```bash
mkdir -p out
javac -d out -sourcepath src/main/java src/main/java/com/urlshortener/App.java
java -cp out:src/main/resources com.urlshortener.App
```

## API
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/shorten` | Body `{"url":"https://example.com"}` -> `201` with short code |
| GET | `/{code}` | `302` redirect to the original URL, counts a click |
| GET | `/stats/{code}` | Original URL, clicks, created time |

## Future improvements
SQL database (JDBC + MySQL/SQLite), JUnit tests, custom aliases, link expiry, Docker.

Author: Chaitanya
