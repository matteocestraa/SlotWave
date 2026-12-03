package it.uniroma2.ispw.slotwave.bean;

import java.time.LocalDateTime;

public record WaitlistEntryBean(String id, String resourceName, LocalDateTime waitedStart, String state,
                                LocalDateTime offeredStart, LocalDateTime offerExpiresAt) {
    public boolean isOffered() {
        return "OFFERED".equals(state);
    }
}
