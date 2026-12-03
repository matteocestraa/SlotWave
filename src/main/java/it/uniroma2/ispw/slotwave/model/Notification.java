package it.uniroma2.ispw.slotwave.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class Notification implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String userId;
    private final String message;
    private final LocalDateTime createdAt;
    private boolean read;

    public Notification(String id, String userId, String message, LocalDateTime createdAt, boolean read) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.message = Objects.requireNonNull(message);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.read = read;
    }

    public void markRead() {
        read = true;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return read;
    }
}
