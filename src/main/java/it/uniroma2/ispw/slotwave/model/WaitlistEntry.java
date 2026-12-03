package it.uniroma2.ispw.slotwave.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class WaitlistEntry implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String userId;
    private final String slotId;
    private final LocalDateTime joinedAt;
    private WaitlistState state;
    private String offeredSlotId;
    private LocalDateTime offerExpiresAt;

    public WaitlistEntry(String id, String userId, String slotId, LocalDateTime joinedAt) {
        this(id, userId, slotId, joinedAt, WaitlistState.WAITLISTED, null, null);
    }

    public WaitlistEntry(String id, String userId, String slotId, LocalDateTime joinedAt,
                         WaitlistState state, String offeredSlotId, LocalDateTime offerExpiresAt) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.slotId = Objects.requireNonNull(slotId);
        this.joinedAt = Objects.requireNonNull(joinedAt);
        this.state = Objects.requireNonNull(state);
        this.offeredSlotId = offeredSlotId;
        this.offerExpiresAt = offerExpiresAt;
    }

    public void offer(String freedSlotId, LocalDateTime expiresAt) {
        requireState(WaitlistState.WAITLISTED);
        this.offeredSlotId = Objects.requireNonNull(freedSlotId);
        this.offerExpiresAt = Objects.requireNonNull(expiresAt);
        this.state = WaitlistState.OFFERED;
    }

    public void confirm() {
        requireState(WaitlistState.OFFERED);
        state = WaitlistState.CONFIRMED;
    }

    public void expire() {
        requireState(WaitlistState.OFFERED);
        state = WaitlistState.EXPIRED;
    }

    public void leave() {
        if (!state.isActive()) {
            throw new IllegalStateException("Entry " + id + " is already closed (" + state + ")");
        }
        state = WaitlistState.LEFT;
    }

    public boolean isOfferExpired(LocalDateTime now) {
        return state == WaitlistState.OFFERED && now.isAfter(offerExpiresAt);
    }

    private void requireState(WaitlistState expected) {
        if (state != expected) {
            throw new IllegalStateException("Entry " + id + " is " + state + ", expected " + expected);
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

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public WaitlistState getState() {
        return state;
    }

    public String getOfferedSlotId() {
        return offeredSlotId;
    }

    public LocalDateTime getOfferExpiresAt() {
        return offerExpiresAt;
    }
}
