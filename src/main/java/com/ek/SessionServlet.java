package com.ek;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * SessionServlet — reports who is signed in.
 *
 * <p>Location: {@code src/main/java/com/ek/SessionServlet.java}<br>
 * Configured in web.xml as "SessionServlet" → {@code /session}.</p>
 *
 * <p>GET /session answers one of:</p>
 * <pre>
 *   {"authenticated":false}
 *   {"authenticated":true,"name":"Ek Admin","email":"admin@ek.dev"}
 * </pre>
 * <p>The dashboard calls it on load and redirects guests to the login page.</p>
 */
public class SessionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // false = do not create a session just to read it.
        HttpSession session = request.getSession(false);
        Object name = session == null ? null : session.getAttribute("userName");
        Object email = session == null ? null : session.getAttribute("userEmail");

        String json;
        if (name == null) {
            json = "{\"authenticated\":false}";
        } else {
            json = "{"
                    + "\"authenticated\":true,"
                    + "\"name\":\"" + Json.escape(String.valueOf(name)) + "\","
                    + "\"email\":\"" + Json.escape(String.valueOf(email)) + "\""
                    + "}";
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write(json);
    }
}
