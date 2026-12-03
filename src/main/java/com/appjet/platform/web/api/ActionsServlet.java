package com.appjet.platform.web.api;

import com.appjet.platform.model.Activity;
import com.appjet.platform.store.UserStore;
import com.appjet.platform.web.ApiServlet;
import com.appjet.platform.web.Json;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Runs a dashboard quick action and records it in the member's activity feed. */
public class ActionsServlet extends ApiServlet {

    private record Action(String toast, String title, String detail, String icon) {
    }

    private static final Map<String, Action> ACTIONS = Map.of(
            "project", new Action("New project created", "Project created",
                    "Draft project added to your workspace", "folder"),
            "invite", new Action("Invite link copied", "Teammate invited",
                    "Workspace invite shared with your team", "users"),
            "report", new Action("Report is ready", "Report exported",
                    "Weekly workspace summary generated", "download"),
            "message", new Action("Team channel opened", "Message sent",
                    "Your team channel is up to date", "message"));

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long userId = currentUserId(req);
        if (userId == null) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED, Json.obj(
                    "ok", false, "message", "Please sign in to continue."));
            return;
        }

        String id = param(req, "action").toLowerCase(Locale.ROOT);
        Action action = ACTIONS.get(id);
        if (action == null) {
            fieldError(resp, HttpServletResponse.SC_BAD_REQUEST, "action", "Unknown quick action.");
            return;
        }

        UserStore.get().recordActivity(userId, action.title(), action.detail(), action.icon());

        List<Object> activity = new ArrayList<>();
        for (Activity entry : UserStore.get().recentActivity(userId, 6)) {
            activity.add(Json.obj(
                    "id", entry.id(),
                    "title", entry.title(),
                    "detail", entry.detail(),
                    "icon", entry.icon(),
                    "timeAgo", timeAgo(entry.createdAt())));
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("ok", true);
        payload.put("message", action.toast());
        payload.put("activity", activity);
        writeJson(resp, HttpServletResponse.SC_OK, payload);
    }
}
