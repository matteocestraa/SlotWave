package it.uniroma2.ispw.slotwave.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class Slot implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String resourceId;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final int capacity;

    public Slot(String id, String resourceId, LocalDateTime start, LocalDateTime end, int capacity) {
        this.id = Objects.requireNonNull(id);
        this.resourceId = Objects.requireNonNull(resourceId);
        this.start = Objects.requireNonNull(start);
        this.end = Objects.requireNonNull(end);
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("A slot must end after it starts");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("The capacity must be positive");
        }
        this.capacity = capacity;
    }

    public int residualCapacity(long confirmedBookings) {
        return (int) Math.max(0, capacity - confirmedBookings);
    }

    public boolean hasStarted(LocalDateTime now) {
        return !now.isBefore(start);
    }

    public String getId() {
        return id;
    }

    public String getResourceId() {
        return resourceId;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public int getCapacity() {
        return capacity;
    }
}
