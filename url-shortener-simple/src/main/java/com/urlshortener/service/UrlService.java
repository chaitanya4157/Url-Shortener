package com.urlshortener.service;

import com.urlshortener.exception.InvalidUrlException;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.model.ShortUrl;
import com.urlshortener.repository.UrlRepository;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.SecureRandom;
import java.time.Instant;

/** Business logic: validation, code generation, click counting. */
public class UrlService {

    private static final String ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CODE_LENGTH = 6;

    private final UrlRepository repository;
    private final SecureRandom random = new SecureRandom();

    public UrlService(UrlRepository repository) {
        this.repository = repository;
    }

    /** Returns the existing short link if this URL was shortened before. */
    public ShortUrl shorten(String rawUrl) {
        String url = rawUrl == null ? "" : rawUrl.trim();
        if (!isValidUrl(url)) {
            throw new InvalidUrlException("Please enter a valid http/https URL.");
        }
        return repository.findByOriginalUrl(url).orElseGet(() -> {
            ShortUrl created = new ShortUrl(generateUniqueCode(), url, 0, Instant.now().toString());
            repository.save(created);
            return created;
        });
    }

    /** Looks up the original URL and counts one click. */
    public String resolve(String code) {
        ShortUrl found = repository.findByCode(code)
                .orElseThrow(() -> new UrlNotFoundException(code));
        repository.incrementClicks(code);
        return found.originalUrl();
    }

    public ShortUrl getStats(String code) {
        return repository.findByCode(code).orElseThrow(() -> new UrlNotFoundException(code));
    }

    public static boolean isValidUrl(String url) {
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            return scheme != null
                    && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                    && uri.getHost() != null;
        } catch (URISyntaxException e) {
            return false;
        }
    }

    private String generateUniqueCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
            }
            code = sb.toString();
        } while (repository.findByCode(code).isPresent());
        return code;
    }
}
