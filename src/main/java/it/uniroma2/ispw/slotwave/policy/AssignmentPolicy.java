package it.uniroma2.ispw.slotwave.policy;

import it.uniroma2.ispw.slotwave.exception.NoEligibleCandidateException;
import it.uniroma2.ispw.slotwave.model.PolicyType;
import it.uniroma2.ispw.slotwave.model.Slot;

import java.util.List;

public interface AssignmentPolicy {
    WaitlistCandidate selectNext(Slot freedSlot, List<WaitlistCandidate> candidates) throws NoEligibleCandidateException;

    PolicyType getType();
}
