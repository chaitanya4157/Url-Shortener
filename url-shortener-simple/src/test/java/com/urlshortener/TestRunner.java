package com.urlshortener;

import com.urlshortener.exception.InvalidUrlException;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.model.ShortUrl;
import com.urlshortener.repository.FileUrlRepository;
import com.urlshortener.repository.InMemoryUrlRepository;
import com.urlshortener.service.UrlService;
import java.nio.file.Files;
import java.nio.file.Path;

/** Simple unit tests that run with plain Java (no JUnit download needed). */
public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        test("shorten creates a 6-character code", () -> {
            ShortUrl s = newService().shorten("https://example.com");
            check(s.code().length() == 6, "code length should be 6");
            check(s.originalUrl().equals("https://example.com"), "original url should match");
        });

        test("same URL returns the same code", () -> {
            UrlService svc = newService();
            check(svc.shorten("https://example.com").code().equals(svc.shorten("https://example.com").code()),
                    "codes should match");
        });

        test("invalid URLs are rejected", () -> {
            UrlService svc = newService();
            expectInvalid(svc, "not-a-url");
            expectInvalid(svc, "ftp://example.com");
            expectInvalid(svc, null);
        });

        test("resolve returns original URL and counts clicks", () -> {
            UrlService svc = newService();
            String code = svc.shorten("https://example.com").code();
            check(svc.resolve(code).equals("https://example.com"), "should resolve");
            svc.resolve(code);
            check(svc.getStats(code).clicks() == 2, "clicks should be 2");
        });

        test("unknown code throws UrlNotFoundException", () -> {
            try {
                newService().resolve("zzzzzz");
                check(false, "should have thrown");
            } catch (UrlNotFoundException expected) {
                // ok
            }
        });

        test("URL validation rules", () -> {
            check(UrlService.isValidUrl("http://localhost:8080/a?b=1"), "http url valid");
            check(!UrlService.isValidUrl("example.com"), "no scheme invalid");
            check(!UrlService.isValidUrl(""), "empty invalid");
        });

        test("data is still there after restart (file storage)", () -> {
            Path file = Files.createTempDirectory("urltest").resolve("urls.txt");
            UrlService first = new UrlService(new FileUrlRepository(file));
            String code = first.shorten("https://example.com/page?x=1").code();
            first.resolve(code);

            UrlService second = new UrlService(new FileUrlRepository(file)); // "restart"
            check(second.getStats(code).originalUrl().equals("https://example.com/page?x=1"), "url saved");
            check(second.getStats(code).clicks() == 1, "clicks saved");
        });

        System.out.println();
        System.out.println("Tests passed: " + passed + ", failed: " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static UrlService newService() {
        return new UrlService(new InMemoryUrlRepository());
    }

    private static void expectInvalid(UrlService svc, String url) {
        try {
            svc.shorten(url);
            check(false, "should have rejected: " + url);
        } catch (InvalidUrlException expected) {
            // ok
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private interface Body {
        void run() throws Exception;
    }

    private static void test(String name, Body body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("FAIL  " + name + "  ->  " + t.getMessage());
        }
    }
}
