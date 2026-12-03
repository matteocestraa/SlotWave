package it.uniroma2.ispw.slotwave.model;

public enum WaitlistState {
    WAITLISTED,
    OFFERED,
    CONFIRMED,
    EXPIRED,
    LEFT;

    public boolean isActive() {
        return this == WAITLISTED || this == OFFERED;
    }
}
