package com.urlshortener.repository;

import com.urlshortener.model.ShortUrl;
import java.util.Optional;

/**
 * Describes WHAT the data layer can do, not HOW (abstraction).
 * The service depends on this interface, so the database can be swapped
 * (SQLite, MySQL, in-memory for tests) without changing the service.
 */
public interface UrlRepository {
    Optional<ShortUrl> findByCode(String code);

    Optional<ShortUrl> findByOriginalUrl(String originalUrl);

    void save(ShortUrl shortUrl);

    void incrementClicks(String code);
}
