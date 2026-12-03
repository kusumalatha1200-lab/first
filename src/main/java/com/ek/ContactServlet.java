package com.ek;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ContactServlet — handles the contact form.
 *
 * <p>Location: {@code src/main/java/com/ek/ContactServlet.java}<br>
 * Configured in web.xml as "ContactServlet" → {@code /contact}.</p>
 *
 * <ul>
 *   <li>POST /contact  → validates name, email and message, stores the message and
 *       returns {@code {"ok":true,"message":"...","reference":"EK-1042"}}</li>
 *   <li>GET  /contact  → returns {@code {"ok":true,"count":3}} for the dashboard card</li>
 * </ul>
 *
 * <p>Messages are kept in memory so the project needs no database. Restarting the
 * server clears them; replacing the list with JDBC is the natural next step.</p>
 */
public class ContactServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /** Newest messages first, capped so the demo cannot grow without limit. */
    private static final List<String> MESSAGES = new ArrayList<>();
    private static final AtomicInteger REFERENCE = new AtomicInteger(1000);
    private static final int MAX_MESSAGES = 200;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int count;
        synchronized (MESSAGES) {
            count = MESSAGES.size();
        }
        write(response, HttpServletResponse.SC_OK,
                "{\"ok\":true,\"count\":" + count + "}");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String name = clean(request.getParameter("name"));
        String email = clean(request.getParameter("email"));
        String message = clean(request.getParameter("message"));

        // Server-side validation: the browser can be bypassed, so check again here.
        if (name.length() < 2) {
            write(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"ok\":false,\"field\":\"name\",\"message\":\"Please enter your name.\"}");
            return;
        }
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")) {
            write(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"ok\":false,\"field\":\"email\",\"message\":\"Please enter a valid email address.\"}");
            return;
        }
        if (message.length() < 10) {
            write(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"ok\":false,\"field\":\"message\",\"message\":\"Please write at least 10 characters.\"}");
            return;
        }

        String reference = "EK-" + REFERENCE.incrementAndGet();

        synchronized (MESSAGES) {
            if (MESSAGES.size() >= MAX_MESSAGES) {
                MESSAGES.remove(MESSAGES.size() - 1);
            }
            MESSAGES.add(0, reference + " | " + name + " <" + email + "> | " + message);
        }

        write(response, HttpServletResponse.SC_OK,
                "{\"ok\":true,"
                        + "\"reference\":\"" + Json.escape(reference) + "\","
                        + "\"message\":\"" + Json.escape("Thanks, " + name + " — your message is in.") + "\"}");
    }

    /** Trims the value and treats a missing parameter as empty text. */
    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    /** Writes a JSON body with UTF-8 encoding and no caching. */
    private static void write(HttpServletResponse response, int status, String json) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write(json);
    }
}
