package it.uniroma2.ispw.slotwave.policy;

import it.uniroma2.ispw.slotwave.model.PolicyType;

import java.util.Comparator;

public class FifoPolicy extends AbstractSameSlotPolicy {
    @Override
    protected Comparator<WaitlistCandidate> ranking() {
        return byJoinTime();
    }

    @Override
    public PolicyType getType() {
        return PolicyType.FIFO;
    }
}
