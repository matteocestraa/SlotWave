package it.uniroma2.ispw.slotwave.bean;

import java.time.LocalDateTime;

public record SlotBean(String id, String resourceId, String resourceName, LocalDateTime start, LocalDateTime end,
                       int capacity, int residual, int waitlistSize) {
    public boolean isFull() {
        return residual == 0;
    }
}
