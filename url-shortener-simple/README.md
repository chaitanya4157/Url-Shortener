## URL Shortener (Java)

A URL shortener built with core Java only: no frameworks, no build tools, no extra downloads. Paste a long link, get a short one, and track how many times it was clicked.

# Features
- Shorten any valid http/https URL into a 6-character code
- Same URL always returns the same short code
- HTTP 302 redirect with click counting
- Stats endpoint for each link
- Links are saved to a file, so they survive restarts
- Simple web page + JSON REST API
- Unit tests
  
# Tech Stack

Java 17+, built-in com.sun.net.httpserver, file-based storage

Requirements
- JDK 17 or newer (the full JDK, not only the runtime)
- Check with javac -version. If it prints a version, you are ready.
## Project Structure


## Project Structure


## Project Structure

## Project Structure

<pre>
Url-Shortener/
├── run.bat                             # Windows: compile and start the app
├── run-tests.bat                       # Windows: compile and run the tests
├── README.md
├── .gitignore
└── src/
    ├── main/
    │   ├── java/com/urlshortener/
    │   │   ├── App.java                # Entry point, starts the server
    │   │   ├── model/                  # ShortUrl record
    │   │   ├── exception/              # Custom exceptions
    │   │   ├── repository/             # UrlRepository, FileUrlRepository
    │   │   ├── service/                # UrlService (business logic)
    │   │   └── web/                    # Router (HTTP endpoints)
    │   └── resources/
    │       └── index.html              # Web page
    └── test/java/com/urlshortener/
        ├── TestRunner.java             # Unit tests
        └── repository/                 # In-memory repository for tests
</pre>

        
# Design (OOP, layered)

Router (web)  ->  UrlService (business logic)  ->  UrlRepository (interface)
                                                        ^
                                     FileUrlRepository  /  InMemoryUrlRepository (tests)
                                     
- Abstraction / polymorphism: the service depends on the UrlRepository interface, so storage can be swapped (file today, SQL database later).
- Encapsulation: ShortUrl is an immutable record.
- Custom exceptions: InvalidUrlException -> HTTP 400, UrlNotFoundException -> HTTP 404.
# How to Run

# Open a terminal in the project folder (the one that contains src and run.bat).

# Windows (PowerShell or VS Code terminal)
powershell
mkdir out -Force
javac -d out -sourcepath src\main\java src\main\java\com\urlshortener\App.java
java -cp "out;src\main\resources" com.urlshortener.App

Shortcut: run .\run.bat (or double-click run.bat) to do the same three steps.

# Mac / Linux
bash
mkdir -p out
javac -d out -sourcepath src/main/java src/main/java/com/urlshortener/App.java
java -cp out:src/main/resources com.urlshortener.App

When you see URL Shortener running at http://localhost:8080, open http://localhost:8080 in your browser. Press Ctrl + C in the terminal to stop.

Use a different port
System	Command (run before the java command)
Windows PowerShell	$env:PORT=9090
Windows cmd	set PORT=9090
Mac / Linux	export PORT=9090
How to Run the Tests

# Windows (PowerShell or VS Code terminal)
powershell
mkdir out -Force
javac -d out -sourcepath "src\main\java;src\test\java" src\test\java\com\urlshortener\TestRunner.java
java -cp out com.urlshortener.TestRunner

Shortcut: run .\run-tests.bat.

# Mac / Linux
bash
mkdir -p out
javac -d out -sourcepath src/main/java:src/test/java src/test/java/com/urlshortener/TestRunner.java
java -cp out com.urlshortener.TestRunner

When you see URL Shortener running at http://localhost:8080, open http://localhost:8080 in your browser. Press Ctrl + C in the terminal to stop.

# Use a different port
System	             Command (run before the java command)
Windows PowerShell	 $env:PORT=9090
Windows cmd	         set PORT=9090
Mac / Linux	         export PORT=9090


# How to Run the Tests
# Windows (PowerShell or VS Code terminal)
powershell
mkdir out -Force
javac -d out -sourcepath "src\main\java;src\test\java" src\test\java\com\urlshortener\TestRunner.java
java -cp out com.urlshortener.TestRunner

Shortcut: run .\run-tests.bat.

# Mac / Linux
bash
mkdir -p out
javac -d out -sourcepath src/main/java:src/test/java src/test/java/com/urlshortener/TestRunner.java
java -cp out com.urlshortener.TestRunner

Expected result:

text
Tests passed: 7, failed: 0

#  How the Tests Work

TestRunner is a plain Java class, so no JUnit or Maven download is needed. It runs 7 tests and prints PASS or FAIL for each one:

a short code has 6 characters
the same URL returns the same code
invalid URLs (not-a-url, ftp://..., null) are rejected
redirecting returns the original URL and counts clicks
an unknown code throws UrlNotFoundException
URL validation rules
saved links are still there after a restart (file storage)

Most tests use InMemoryUrlRepository, a fake storage class, so they run fast and never touch your disk. The restart test uses a real temporary file.

# API
Method	  Endpoint	        Description
POST	   /shorten	Body      {"url":"https://example.com"} -> 201 with the short code
GET	     /{code}	          302 redirect to the original URL, counts a click
GET	     /stats/{code}	    Original URL, clicks, created time


Example:

# Mac / Linux:
curl -X POST http://localhost:8080/shorten -H "Content-Type: application/json" -d '{"url":"https://example.com"}'

# Windows (Command Prompt):
curl -X POST http://localhost:8080/shorten -H "Content-Type: application/json" -d "{\"url\":\"https://example.com\"}"

# Troubleshooting
- javac is not recognized: install the full JDK (for example Temurin 21 from adoptium.net), tick "Add to PATH", then restart the terminal.
- Could not find or load main class: you skipped the javac step, or you are in the wrong folder. Run the commands from the folder that contains src.
- Port 8080 already in use: set another port (see the table above).

# Future Improvements

SQL database (JDBC + MySQL/SQLite), JUnit tests, custom aliases, link expiry, Docker.
















