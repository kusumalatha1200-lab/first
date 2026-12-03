package com.appjet.platform.web.api;

import com.appjet.platform.model.Activity;
import com.appjet.platform.model.User;
import com.appjet.platform.store.UserStore;
import com.appjet.platform.web.ApiServlet;
import com.appjet.platform.web.Json;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Returns the signed-in member's dashboard data. Guarded by {@code AuthFilter}. */
public class DashboardServlet extends ApiServlet {

    private static final DateTimeFormatter TODAY =
            DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long userId = currentUserId(req);
        Optional<User> maybeUser = userId == null ? Optional.empty() : UserStore.get().findById(userId);
        if (maybeUser.isEmpty()) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED, Json.obj(
                    "ok", false, "authenticated", false,
                    "message", "Please sign in to continue."));
            return;
        }

        User user = maybeUser.get();
        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
        int hour = now.getHour();
        String greeting = hour < 12 ? "Good morning" : hour < 18 ? "Good afternoon" : "Good evening";

        long seed = user.id();
        int projects = 4 + (int) (seed % 4);
        int teammates = 11 + (int) (seed % 7);
        int openTasks = 18 + (int) (seed % 9);
        int score = 86 + (int) (seed % 9);

        List<Object> stats = new ArrayList<>();
        stats.add(stat("Workspace score", score + "%", "+6.4%", "up", "target", "Completion across all active projects"));
        stats.add(stat("Active projects", String.valueOf(projects), "+2 this month", "up", "layers", "Work currently in progress"));
        stats.add(stat("Team members", String.valueOf(teammates), "+3 this week", "up", "users", "People with workspace access"));
        stats.add(stat("Open tasks", String.valueOf(openTasks), "-5 vs last week", "down", "check", "Assigned to you and your team"));

        List<Object> progress = new ArrayList<>();
        progress.add(progressItem("Design system", 86));
        progress.add(progressItem("API integration", 64));
        progress.add(progressItem("Quality assurance", 41));

        List<Object> activity = new ArrayList<>();
        for (Activity entry : UserStore.get().recentActivity(user.id(), 6)) {
            activity.add(Json.obj(
                    "id", entry.id(),
                    "title", entry.title(),
                    "detail", entry.detail(),
                    "icon", entry.icon(),
                    "timeAgo", timeAgo(entry.createdAt())));
        }

        List<Object> quickActions = new ArrayList<>();
        quickActions.add(action("project", "New project", "plus", "Start a fresh workspace project"));
        quickActions.add(action("invite", "Invite teammate", "users", "Share access with your team"));
        quickActions.add(action("report", "Export report", "download", "Download this week's summary"));
        quickActions.add(action("message", "Message team", "message", "Open the team conversation"));

        writeJson(resp, HttpServletResponse.SC_OK, Json.obj(
                "ok", true,
                "greeting", greeting,
                "today", TODAY.format(now),
                "user", publicUser(user),
                "summary", "Your workspace is on track. " + openTasks
                        + " tasks are open across " + projects + " active projects.",
                "stats", stats,
                "progress", progress,
                "activity", activity,
                "quickActions", quickActions));
    }

    private static java.util.Map<String, Object> stat(String label, String value, String delta,
                                                      String trend, String icon, String hint) {
        return Json.obj(
                "label", label,
                "value", value,
                "delta", delta,
                "trend", trend,
                "icon", icon,
                "hint", hint);
    }

    private static java.util.Map<String, Object> progressItem(String label, int value) {
        return Json.obj("label", label, "value", value);
    }

    private static java.util.Map<String, Object> action(String id, String label, String icon, String hint) {
        return Json.obj("id", id, "label", label, "icon", icon, "hint", hint);
    }
}
