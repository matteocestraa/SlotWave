package it.uniroma2.ispw.slotwave.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class UnassignedSlotLog implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String tenantId;
    private final String slotId;
    private final LocalDateTime loggedAt;
    private final String reason;

    public UnassignedSlotLog(String id, String tenantId, String slotId, LocalDateTime loggedAt, String reason) {
        this.id = Objects.requireNonNull(id);
        this.tenantId = Objects.requireNonNull(tenantId);
        this.slotId = Objects.requireNonNull(slotId);
        this.loggedAt = Objects.requireNonNull(loggedAt);
        this.reason = Objects.requireNonNull(reason);
    }

    public String getId() {
        return id;
    }

    public String getTenantId() {
        return tenantId;
    }

    public String getSlotId() {
        return slotId;
    }

    public LocalDateTime getLoggedAt() {
        return loggedAt;
    }

    public String getReason() {
        return reason;
    }
}
