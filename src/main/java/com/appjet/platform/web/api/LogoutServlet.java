package com.appjet.platform.web.api;

import com.appjet.platform.web.ApiServlet;
import com.appjet.platform.web.Json;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Ends the current session. */
public class LogoutServlet extends ApiServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        writeJson(resp, HttpServletResponse.SC_OK, Json.obj(
                "ok", true,
                "message", "You have been signed out.",
                "redirect", "/login.html"));
    }
}
