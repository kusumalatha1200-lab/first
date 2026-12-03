package com.ek;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * HelloServlet — the first Java Servlet of the project.
 *
 * <p>Location: {@code src/main/java/com/ek/HelloServlet.java}</p>
 *
 * <p>It is registered in {@code src/main/webapp/WEB-INF/web.xml} under the name
 * "HelloServlet" and mapped to the URL {@code /hello}. The home page calls that URL
 * with {@code fetch("/hello?name=Ava")} and prints the JSON reply, which proves the
 * browser and the Java backend are connected.</p>
 *
 * <p>Request:  GET /hello?name=Ava<br>
 * Response: {"ok":true,"message":"Hello, Ava! ...","name":"Ava","serverTime":"14:32:07"}</p>
 */
public class HelloServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /** Only the time of day is shown, so the JSON stays short and readable. */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Read the optional "name" parameter sent by the page.
        String rawName = request.getParameter("name");
        String name = (rawName == null || rawName.isBlank()) ? "friend" : rawName.trim();

        // 2. Keep the input short so the response stays tidy and safe.
        if (name.length() > 40) {
            name = name.substring(0, 40);
        }

        // 3. Build the answer the Java side sends back.
        String message = "Hello, " + name + "! This reply was built by HelloServlet in Java.";
        String serverTime = LocalDateTime.now().format(TIME_FORMAT);

        // 4. Write a small JSON response. Json.escape keeps user text from breaking it.
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");

        String json = "{"
                + "\"ok\":true,"
                + "\"message\":\"" + Json.escape(message) + "\","
                + "\"name\":\"" + Json.escape(name) + "\","
                + "\"serverTime\":\"" + Json.escape(serverTime) + "\""
                + "}";

        response.getWriter().write(json);
    }
}
