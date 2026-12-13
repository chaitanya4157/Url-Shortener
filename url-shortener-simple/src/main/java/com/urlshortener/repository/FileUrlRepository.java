package com.urlshortener.repository;

import com.urlshortener.model.ShortUrl;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Saves links in a plain text file (one link per line, tab-separated), so
 * your data is still there after you restart the app. Needs no database
 * software and no extra libraries.
 */
public class FileUrlRepository implements UrlRepository {

    private final Path file;
    private final Map<String, ShortUrl> byCode = new LinkedHashMap<>();

    public FileUrlRepository(Path file) {
        this.file = file;
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            if (Files.exists(file)) {
                load();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not open data file: " + file, e);
        }
    }

    private void load() throws IOException {
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            String[] p = line.split("\t", 4); // code, clicks, createdAt, originalUrl
            if (p.length == 4) {
                byCode.put(p[0], new ShortUrl(p[0], p[3], Integer.parseInt(p[1]), p[2]));
            }
        }
    }

    private void persist() {
        List<String> lines = new ArrayList<>();
        for (ShortUrl s : byCode.values()) {
            lines.add(s.code() + "\t" + s.clicks() + "\t" + s.createdAt() + "\t" + s.originalUrl());
        }
        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Could not write data file", e);
        }
    }

    // synchronized: the web server handles several requests at the same time.
    @Override
    public synchronized Optional<ShortUrl> findByCode(String code) {
        return Optional.ofNullable(byCode.get(code));
    }

    @Override
    public synchronized Optional<ShortUrl> findByOriginalUrl(String originalUrl) {
        return byCode.values().stream()
                .filter(s -> s.originalUrl().equals(originalUrl))
                .findFirst();
    }

    @Override
    public synchronized void save(ShortUrl s) {
        byCode.put(s.code(), s);
        persist();
    }

    @Override
    public synchronized void incrementClicks(String code) {
        ShortUrl s = byCode.get(code);
        if (s != null) {
            byCode.put(code, new ShortUrl(s.code(), s.originalUrl(), s.clicks() + 1, s.createdAt()));
            persist();
        }
    }
}
