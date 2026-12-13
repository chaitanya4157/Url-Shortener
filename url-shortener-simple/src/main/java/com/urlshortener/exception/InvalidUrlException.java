package com.urlshortener.exception;

/** Thrown when the user gives a URL that is not a valid http/https link. */
public class InvalidUrlException extends RuntimeException {
    public InvalidUrlException(String message) {
        super(message);
    }
}
