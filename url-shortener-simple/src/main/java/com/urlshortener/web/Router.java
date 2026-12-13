package com.urlshortener.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.urlshortener.exception.InvalidUrlException;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.model.ShortUrl;
import com.urlshortener.service.UrlService;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns HTTP requests into service calls and service results into HTTP responses. */
public class Router implements HttpHandler {

    private static final Pattern URL_FIELD =
            Pattern.compile("\"url\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");
    private static final Pattern CODE_PATH = Pattern.compile("^/([A-Za-z0-9]{1,32})$");

    private final UrlService service;

    public Router(UrlService service) {
        this.service = service;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        try {
            Matcher codeMatch = CODE_PATH.matcher(path);
            if (method.equals("GET") && path.equals("/")) {
                sendHome(ex);
            } else if (method.equals("POST") && path.equals("/shorten")) {
                handleShorten(ex);
            } else if (method.equals("GET") && path.startsWith("/stats/")) {
                handleStats(ex, path.substring("/stats/".length()));
            } else if (method.equals("GET") && codeMatch.matches()) {
                handleRedirect(ex, codeMatch.group(1));
            } else {
                send(ex, 404, "{\"error\":\"Not found\"}");
            }
        } catch (InvalidUrlException e) {
            send(ex, 400, "{\"error\":" + quote(e.getMessage()) + "}");
        } catch (UrlNotFoundException e) {
            send(ex, 404, "{\"error\":" + quote(e.getMessage()) + "}");
        } catch (Exception e) {
            e.printStackTrace();
            send(ex, 500, "{\"error\":\"Internal server error\"}");
        } finally {
            ex.close();
        }
    }

    private void handleShorten(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Matcher m = URL_FIELD.matcher(body);
        String url = m.find() ? unescape(m.group(1)) : null;

        ShortUrl s = service.shorten(url);
        String host = ex.getRequestHeaders().getFirst("Host");
        String json = "{\"code\":" + quote(s.code())
                + ",\"short_url\":" + quote("http://" + host + "/" + s.code())
                + ",\"original_url\":" + quote(s.originalUrl()) + "}";
        send(ex, 201, json);
    }

    private void handleStats(HttpExchange ex, String code) throws IOException {
        ShortUrl s = service.getStats(code);
        String json = "{\"code\":" + quote(s.code())
                + ",\"original_url\":" + quote(s.originalUrl())
                + ",\"clicks\":" + s.clicks()
                + ",\"created_at\":" + quote(s.createdAt()) + "}";
        send(ex, 200, json);
    }

    private void handleRedirect(HttpExchange ex, String code) throws IOException {
        String target = service.resolve(code);
        ex.getResponseHeaders().set("Location", target);
        ex.sendResponseHeaders(302, -1);
    }

    private void sendHome(HttpExchange ex) throws IOException {
        try (InputStream in = Router.class.getResourceAsStream("/index.html")) {
            byte[] page = in.readAllBytes();
            ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            ex.sendResponseHeaders(200, page.length);
            ex.getResponseBody().write(page);
        }
    }

    private void send(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
    }

    private static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private static String unescape(String s) {
        return s.replace("\\/", "/").replace("\\\"", "\"").replace("\\\\", "\\");
    }
}
