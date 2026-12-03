package it.uniroma2.ispw.slotwave.exception;

import java.io.Serial;

public class SlotFullException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String slotId;

    public SlotFullException(String slotId) {
        super("Slot " + slotId + " has no residual capacity");
        this.slotId = slotId;
    }

    public String getSlotId() {
        return slotId;
    }
}
