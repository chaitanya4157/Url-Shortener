package com.urlshortener.repository;

import com.urlshortener.model.ShortUrl;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** A fake repository for tests: no database needed, so tests are fast. */
public class InMemoryUrlRepository implements UrlRepository {
    private final Map<String, ShortUrl> byCode = new HashMap<>();

    @Override
    public synchronized Optional<ShortUrl> findByCode(String code) {
        return Optional.ofNullable(byCode.get(code));
    }

    @Override
    public synchronized Optional<ShortUrl> findByOriginalUrl(String url) {
        return byCode.values().stream().filter(s -> s.originalUrl().equals(url)).findFirst();
    }

    @Override
    public synchronized void save(ShortUrl s) {
        byCode.put(s.code(), s);
    }

    @Override
    public synchronized void incrementClicks(String code) {
        ShortUrl s = byCode.get(code);
        byCode.put(code, new ShortUrl(s.code(), s.originalUrl(), s.clicks() + 1, s.createdAt()));
    }
}
