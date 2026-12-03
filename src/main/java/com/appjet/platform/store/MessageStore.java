package com.appjet.platform.store;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicLong;

/** Bounded in-memory inbox for messages sent through the contact form. */
public final class MessageStore {

    private static final int MAX_MESSAGES = 500;

    private static final MessageStore INSTANCE = new MessageStore();

    private final Deque<Message> messages = new ArrayDeque<>();
    private final AtomicLong ids = new AtomicLong(1);

    private MessageStore() {
    }

    public static MessageStore get() {
        return INSTANCE;
    }

    public Message add(String name, String email, String topic, String body) {
        Message message = new Message(ids.getAndIncrement(), name, email, topic, body, Instant.now());
        synchronized (messages) {
            messages.addFirst(message);
            while (messages.size() > MAX_MESSAGES) {
                messages.removeLast();
            }
        }
        return message;
    }

    public int size() {
        synchronized (messages) {
            return messages.size();
        }
    }

    public record Message(long id, String name, String email, String topic, String body, Instant createdAt) {
    }
}
