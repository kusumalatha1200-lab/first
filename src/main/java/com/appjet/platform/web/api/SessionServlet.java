package com.appjet.platform.web.api;

import com.appjet.platform.model.User;
import com.appjet.platform.store.UserStore;
import com.appjet.platform.web.ApiServlet;
import com.appjet.platform.web.Json;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

/** Reports whether the browser holds a signed-in session. */
public class SessionServlet extends ApiServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long userId = currentUserId(req);
        Optional<User> user = userId == null ? Optional.empty() : UserStore.get().findById(userId);
        if (user.isEmpty()) {
            writeJson(resp, HttpServletResponse.SC_OK, Json.obj("authenticated", false));
            return;
        }
        writeJson(resp, HttpServletResponse.SC_OK, Json.obj(
                "authenticated", true,
                "user", publicUser(user.get())));
    }
}
