package com.urlshortener;

import com.sun.net.httpserver.HttpServer;
import com.urlshortener.repository.FileUrlRepository;
import com.urlshortener.service.UrlService;
import com.urlshortener.web.Router;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;

/** Entry point: connects the layers together and starts the web server. */
public class App {

    public static HttpServer createServer(int port, UrlService service) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new Router(service));
        return server;
    }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        String dataFile = System.getenv().getOrDefault("DATA_FILE", "data/urls.txt");

        UrlService service = new UrlService(new FileUrlRepository(Path.of(dataFile)));
        createServer(port, service).start();
        System.out.println("URL Shortener running at http://localhost:" + port);
        System.out.println("Press Ctrl + C to stop.");
    }
}
