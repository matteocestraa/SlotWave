package it.uniroma2.ispw.slotwave.policy;

import it.uniroma2.ispw.slotwave.exception.NoEligibleCandidateException;
import it.uniroma2.ispw.slotwave.model.PolicyType;
import it.uniroma2.ispw.slotwave.model.Slot;

import java.time.Duration;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;

public class NearestSlotPolicy implements AssignmentPolicy {
    @Override
    public WaitlistCandidate selectNext(Slot freedSlot, List<WaitlistCandidate> candidates) throws NoEligibleCandidateException {
        return candidates.stream()
                .filter(c -> c.waitedSlot().getResourceId().equals(freedSlot.getResourceId()))
                .min(Comparator.comparing((WaitlistCandidate c) -> distance(freedSlot, c.waitedSlot()))
                        .thenComparing(c -> c.entry().getJoinedAt()))
                .orElseThrow(() -> new NoEligibleCandidateException(freedSlot.getId(),
                        "Nessuno e' in attesa per uno slot di questa risorsa (" + getType().getLabel() + ")"));
    }

    private static Duration distance(Slot a, Slot b) {
        return Duration.between(a.getStart().atZone(ZoneId.systemDefault()), b.getStart().atZone(ZoneId.systemDefault())).abs();
    }

    @Override
    public PolicyType getType() {
        return PolicyType.NEAREST_SLOT;
    }
}
