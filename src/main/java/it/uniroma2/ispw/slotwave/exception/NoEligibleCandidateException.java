package it.uniroma2.ispw.slotwave.exception;

import java.io.Serial;

public class NoEligibleCandidateException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String slotId;

    public NoEligibleCandidateException(String slotId, String reason) {
        super(reason);
        this.slotId = slotId;
    }

    public String getSlotId() {
        return slotId;
    }
}
