package com.appjet.platform.web.api;

import com.appjet.platform.security.Validation;
import com.appjet.platform.store.MessageStore;
import com.appjet.platform.web.ApiServlet;
import com.appjet.platform.web.Json;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Accepts a validated message from the contact form. */
public class ContactServlet extends ApiServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String name = param(req, "name");
        String email = param(req, "email");
        String topic = param(req, "subject");
        String message = param(req, "message");

        Map<String, String> errors = new LinkedHashMap<>();
        putIfPresent(errors, "name", Validation.name(name));
        putIfPresent(errors, "email", Validation.email(email));
        putIfPresent(errors, "subject", Validation.topic(topic));
        putIfPresent(errors, "message", Validation.message(message));
        if (!errors.isEmpty()) {
            validationErrors(resp, errors);
            return;
        }

        MessageStore.Message saved = MessageStore.get().add(name, email, topic, message);

        writeJson(resp, HttpServletResponse.SC_CREATED, Json.obj(
                "ok", true,
                "message", "Thanks, " + firstWord(name) + ". Our team replies within one business day.",
                "reference", String.format("NV-%04d", saved.id())));
    }

    private static String firstWord(String name) {
        String trimmed = name.trim();
        int space = trimmed.indexOf(' ');
        return space > 0 ? trimmed.substring(0, space) : trimmed;
    }

    private static void putIfPresent(Map<String, String> errors, String field, String message) {
        if (message != null) {
            errors.put(field, message);
        }
    }
}
