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

/** Creates a member account and signs the new member in. */
public class RegisterServlet extends ApiServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String name = param(req, "name");
        String email = param(req, "email");
        String password = rawParam(req, "password");

        Map<String, String> errors = new LinkedHashMap<>();
        putIfPresent(errors, "name", Validation.name(name));
        putIfPresent(errors, "email", Validation.email(email));
        putIfPresent(errors, "password", Validation.password(password));
        if (!errors.isEmpty()) {
            validationErrors(resp, errors);
            return;
        }

        if (UserStore.get().emailExists(email)) {
            fieldError(resp, HttpServletResponse.SC_CONFLICT, "email",
                    "An account with this email already exists. Try signing in instead.");
            return;
        }

        Optional<User> created = UserStore.get().register(name, email, password);
        if (created.isEmpty()) {
            fieldError(resp, HttpServletResponse.SC_CONFLICT, "email",
                    "An account with this email already exists. Try signing in instead.");
            return;
        }

        User user = created.get();
        HttpSession session = req.getSession(true);
        req.changeSessionId();
        session.setAttribute(SESSION_USER_ID, user.id());
        session.setMaxInactiveInterval(60 * 60);

        writeJson(resp, HttpServletResponse.SC_CREATED, Json.obj(
                "ok", true,
                "message", "Welcome to Nova, " + user.firstName() + ".",
                "redirect", "/dashboard.html",
                "user", publicUser(user)));
    }

    private static void putIfPresent(Map<String, String> errors, String field, String message) {
        if (message != null) {
            errors.put(field, message);
        }
    }
}
