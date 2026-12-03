package it.uniroma2.ispw.slotwave.policy;

import it.uniroma2.ispw.slotwave.exception.NoEligibleCandidateException;
import it.uniroma2.ispw.slotwave.model.Slot;

import java.util.Comparator;
import java.util.List;

public abstract class AbstractSameSlotPolicy implements AssignmentPolicy {
    @Override
    public WaitlistCandidate selectNext(Slot freedSlot, List<WaitlistCandidate> candidates) throws NoEligibleCandidateException {
        return candidates.stream()
                .filter(c -> c.waitedSlot().getId().equals(freedSlot.getId()))
                .min(ranking())
                .orElseThrow(() -> new NoEligibleCandidateException(freedSlot.getId(),
                        "Nessuno e' in attesa per questo slot (" + getType().getLabel() + ")"));
    }

    protected abstract Comparator<WaitlistCandidate> ranking();

    protected static Comparator<WaitlistCandidate> byJoinTime() {
        return Comparator.comparing((WaitlistCandidate c) -> c.entry().getJoinedAt());
    }
}
