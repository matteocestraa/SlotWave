package it.uniroma2.ispw.slotwave.bean;

public record ReservationOutcomeBean(Outcome outcome, String referenceId, String message) {
    public enum Outcome {
        BOOKED,
        WAITLISTED
    }

    public boolean isBooked() {
        return outcome == Outcome.BOOKED;
    }
}
