package it.uniroma2.ispw.slotwave.policy;

import it.uniroma2.ispw.slotwave.model.PolicyType;

import java.util.Comparator;

public class PriorityScorePolicy extends AbstractSameSlotPolicy {
    @Override
    protected Comparator<WaitlistCandidate> ranking() {
        return Comparator.comparingInt(WaitlistCandidate::priorityScore).reversed().thenComparing(byJoinTime());
    }

    @Override
    public PolicyType getType() {
        return PolicyType.PRIORITY_SCORE;
    }
}
