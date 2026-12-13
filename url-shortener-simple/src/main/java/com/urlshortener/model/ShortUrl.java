package com.urlshortener.model;

/** One shortened link. A record is an immutable data holder (Java 16+). */
public record ShortUrl(String code, String originalUrl, int clicks, String createdAt) {
}
