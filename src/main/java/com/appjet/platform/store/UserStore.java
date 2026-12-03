package com.appjet.platform.store;

import com.appjet.platform.model.Activity;
import com.appjet.platform.model.User;
import com.appjet.platform.security.Passwords;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory user and activity store.
 *
 * <p>Kept deliberately small and swappable: replacing this class with a JDBC-backed
 * implementation is the only change required to persist members across restarts.</p>
 */
public final class UserStore {

    private static final int MAX_ACTIVITY = 20;

    private static final UserStore INSTANCE = new UserStore();

    private final Map<String, User> usersByEmail = new ConcurrentHashMap<>();
    private final Map<Long, Deque<Activity>> activityByUser = new ConcurrentHashMap<>();
    private final AtomicLong userIds = new AtomicLong(1000);
    private final AtomicLong activityIds = new AtomicLong(1);

    private UserStore() {
        seedDemoAccount();
    }

    public static UserStore get() {
        return INSTANCE;
    }

    private void seedDemoAccount() {
        User demo = new User(
                userIds.incrementAndGet(),
                "Ava Bennett",
                "demo@appjet.dev",
                Passwords.hash("Demo1234"),
                Instant.now().minus(214, ChronoUnit.DAYS));
        usersByEmail.put(demo.email(), demo);

        Deque<Activity> feed = new ArrayDeque<>();
        feed.add(activity("Design system published", "12 components synced to the shared library", "layers",
                Instant.now().minus(2, ChronoUnit.HOURS)));
        feed.add(activity("Sprint review completed", "Team Velocity closed 18 of 22 tasks", "check",
                Instant.now().minus(6, ChronoUnit.HOURS)));
        feed.add(activity("New teammate joined", "Noah Fisher accepted the workspace invite", "users",
                Instant.now().minus(1, ChronoUnit.DAYS)));
        feed.add(activity("Workspace created", "Your Nova workspace is ready to use", "sparkles",
                Instant.now().minus(3, ChronoUnit.DAYS)));
        activityByUser.put(demo.id(), feed);
    }

    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(usersByEmail.get(normalize(email)));
    }

    public Optional<User> findById(long id) {
        return usersByEmail.values().stream().filter(user -> user.id() == id).findFirst();
    }

    public boolean emailExists(String email) {
        return email != null && usersByEmail.containsKey(normalize(email));
    }

    /** Returns the created user, or empty when the email is already registered. */
    public Optional<User> register(String name, String email, String rawPassword) {
        String normalized = normalize(email);
        User user = new User(
                userIds.incrementAndGet(),
                name.trim(),
                normalized,
                Passwords.hash(rawPassword),
                Instant.now());
        if (usersByEmail.putIfAbsent(normalized, user) != null) {
            return Optional.empty();
        }
        Deque<Activity> feed = new ArrayDeque<>();
        feed.add(activity("Workspace created", "Welcome to Nova — your workspace is ready", "sparkles", Instant.now()));
        activityByUser.put(user.id(), feed);
        return Optional.of(user);
    }

    public Optional<User> authenticate(String email, String rawPassword) {
        return findByEmail(email).filter(user -> Passwords.verify(rawPassword, user.passwordHash()));
    }

    public List<Activity> recentActivity(long userId, int limit) {
        Deque<Activity> feed = activityByUser.get(userId);
        if (feed == null) {
            return List.of();
        }
        List<Activity> snapshot;
        synchronized (feed) {
            snapshot = new ArrayList<>(feed);
        }
        return snapshot.size() > limit ? snapshot.subList(0, limit) : snapshot;
    }

    public Activity recordActivity(long userId, String title, String detail, String icon) {
        Deque<Activity> feed = activityByUser.computeIfAbsent(userId, key -> new ArrayDeque<>());
        Activity entry = activity(title, detail, icon, Instant.now());
        synchronized (feed) {
            feed.addFirst(entry);
            while (feed.size() > MAX_ACTIVITY) {
                feed.removeLast();
            }
        }
        return entry;
    }

    private Activity activity(String title, String detail, String icon, Instant createdAt) {
        return new Activity(activityIds.getAndIncrement(), title, detail, icon, createdAt);
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
