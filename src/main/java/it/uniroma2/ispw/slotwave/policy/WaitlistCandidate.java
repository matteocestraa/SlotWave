package it.uniroma2.ispw.slotwave.policy;

import it.uniroma2.ispw.slotwave.model.Slot;
import it.uniroma2.ispw.slotwave.model.WaitlistEntry;

public record WaitlistCandidate(WaitlistEntry entry, Slot waitedSlot, int priorityScore) {
}
