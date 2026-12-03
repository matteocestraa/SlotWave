package it.uniroma2.ispw.slotwave.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class Booking implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String userId;
    private final String slotId;
    private final LocalDateTime createdAt;
    private BookingState state;

    public Booking(String id, String userId, String slotId, LocalDateTime createdAt, BookingState state) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.slotId = Objects.requireNonNull(slotId);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.state = Objects.requireNonNull(state);
    }

    public void cancel() {
        requireConfirmed();
        state = BookingState.CANCELLED;
    }

    public void complete() {
        requireConfirmed();
        state = BookingState.COMPLETED;
    }

    public boolean isConfirmed() {
        return state == BookingState.CONFIRMED;
    }

    private void requireConfirmed() {
        if (state != BookingState.CONFIRMED) {
            throw new IllegalStateException("Booking " + id + " is " + state + ", not CONFIRMED");
        }
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getSlotId() {
        return slotId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public BookingState getState() {
        return state;
    }
}
