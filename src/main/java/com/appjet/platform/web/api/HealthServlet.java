package com.appjet.platform.web.api;

import com.appjet.platform.web.ApiServlet;
import com.appjet.platform.web.Json;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Lightweight readiness probe used by the container health check. */
public class HealthServlet extends ApiServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        writeJson(resp, HttpServletResponse.SC_OK, Json.obj(
                "status", "ok",
                "app", "nova-platform",
                "version", "1.0.0",
                "time", java.time.Instant.now().toString()));
    }
}
