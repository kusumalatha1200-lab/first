package com.appjet.platform.web;

import com.appjet.platform.model.User;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Base class with shared JSON responses, parameter helpers and session access. */
public abstract class ApiServlet extends HttpServlet {

    public static final String SESSION_USER_ID = "nova.userId";

    private static final DateTimeFormatter MONTH_YEAR =
            DateTimeFormatter.ofPattern("MMMM uuuu", Locale.ENGLISH).withZone(ZoneOffset.UTC);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        writeJson(resp, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                Json.obj("ok", false, "message", "This endpoint expects a POST request."));
    }

    protected void writeJson(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.getWriter().write(Json.write(body));
    }

    protected void fieldError(HttpServletResponse resp, int status, String field, String message)
            throws IOException {
        writeJson(resp, status, Json.obj(
                "ok", false,
                "message", message,
                "errors", Json.obj(field, message)));
    }

    protected void validationErrors(HttpServletResponse resp, Map<String, String> errors) throws IOException {
        Map<String, Object> payload = Json.obj(
                "ok", false,
                "message", "Please check the highlighted fields.",
                "errors", new LinkedHashMap<String, Object>(errors));
        writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, payload);
    }

    protected String param(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return value == null ? "" : value.trim();
    }

    protected String rawParam(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return value == null ? "" : value;
    }

    protected Long currentUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object id = session.getAttribute(SESSION_USER_ID);
        return id instanceof Long value ? value : null;
    }

    protected static Map<String, Object> publicUser(User user) {
        return Json.obj(
                "name", user.name(),
                "firstName", user.firstName(),
                "initials", user.initials(),
                "email", user.email(),
                "memberSince", MONTH_YEAR.format(user.createdAt()));
    }

    /** Human friendly relative time such as "2 hours ago". */
    protected static String timeAgo(Instant instant) {
        long minutes = ChronoUnit.MINUTES.between(instant, Instant.now());
        if (minutes < 1) {
            return "Just now";
        }
        if (minutes < 60) {
            return minutes + (minutes == 1 ? " minute ago" : " minutes ago");
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return hours + (hours == 1 ? " hour ago" : " hours ago");
        }
        long days = hours / 24;
        if (days < 7) {
            return days + (days == 1 ? " day ago" : " days ago");
        }
        long weeks = days / 7;
        return weeks + (weeks == 1 ? " week ago" : " weeks ago");
    }
}
