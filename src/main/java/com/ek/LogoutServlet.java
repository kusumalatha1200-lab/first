package com.ek;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * LogoutServlet — ends the session.
 *
 * <p>Location: {@code src/main/java/com/ek/LogoutServlet.java}<br>
 * Configured in web.xml as "LogoutServlet" → {@code /logout}.</p>
 *
 * <p>POST /logout removes the session and returns {@code {"ok":true}}. The dashboard
 * then sends the visitor back to the home page.</p>
 */
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write("{\"ok\":true}");
    }
}
