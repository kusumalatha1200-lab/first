package com.appjet.platform.web.api;

import com.appjet.platform.model.User;
import com.appjet.platform.security.Validation;
import com.appjet.platform.store.UserStore;
import com.appjet.platform.web.ApiServlet;
import com.appjet.platform.web.Json;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Verifies credentials and starts an authenticated session. */
public class LoginServlet extends ApiServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String email = param(req, "email");
        String password = rawParam(req, "password");

        Map<String, String> errors = new LinkedHashMap<>();
        if (Validation.email(email) != null) {
            errors.put("email", "Please enter a valid email address.");
        }
        if (password.isEmpty()) {
            errors.put("password", "Please enter your password.");
        }
        if (!errors.isEmpty()) {
            validationErrors(resp, errors);
            return;
        }

        Optional<User> user = UserStore.get().authenticate(email, password);
        if (user.isEmpty()) {
            fieldError(resp, HttpServletResponse.SC_UNAUTHORIZED, "password",
                    "That email and password combination does not match our records.");
            return;
        }

        HttpSession session = req.getSession(true);
        req.changeSessionId();
        session.setAttribute(SESSION_USER_ID, user.get().id());
        session.setMaxInactiveInterval(60 * 60);

        writeJson(resp, HttpServletResponse.SC_OK, Json.obj(
                "ok", true,
                "message", "Welcome back, " + user.get().firstName() + ".",
                "redirect", "/dashboard.html",
                "user", publicUser(user.get())));
    }
}
