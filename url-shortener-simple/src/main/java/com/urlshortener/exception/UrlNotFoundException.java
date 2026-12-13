package com.urlshortener.exception;

/** Thrown when a short code does not exist in the database. */
public class UrlNotFoundException extends RuntimeException {
    public UrlNotFoundException(String code) {
        super("Short URL not found: " + code);
    }
}
