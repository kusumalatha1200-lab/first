package com.ek;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * LoginServlet — signs a user in.
 *
 * <p>Location: {@code src/main/java/com/ek/LoginServlet.java}<br>
 * Configured in web.xml as "LoginServlet" → {@code /login}.</p>
 *
 * <p>POST /login with {@code email} and {@code password} form fields. On success the
 * servlet stores the user in the HTTP session and answers
 * {@code {"ok":true,"name":"Ek Admin","redirect":"dashboard.html"}}.</p>
 *
 * <p>For a beginner project the account is a constant. Move these two values into a
 * database table when you are ready to support real users.</p>
 */
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String DEMO_EMAIL = "admin@ek.dev";
    private static final String DEMO_PASSWORD = "hello123";
    private static final String DEMO_NAME = "Ek Admin";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");
        email = email == null ? "" : email.trim();
        password = password == null ? "" : password;

        boolean valid = DEMO_EMAIL.equalsIgnoreCase(email) && DEMO_PASSWORD.equals(password);

        if (!valid) {
            write(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "{\"ok\":false,\"message\":\"Email or password is incorrect.\"}");
            return;
        }

        // Reuse the session if there is one, otherwise create it.
        HttpSession session = request.getSession(true);
        session.setAttribute("userName", DEMO_NAME);
        session.setAttribute("userEmail", DEMO_EMAIL);
        session.setMaxInactiveInterval(30 * 60);

        write(response, HttpServletResponse.SC_OK,
                "{\"ok\":true,\"name\":\"" + Json.escape(DEMO_NAME) + "\",\"redirect\":\"dashboard.html\"}");
    }

    private static void write(HttpServletResponse response, int status, String json) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write(json);
    }
}
