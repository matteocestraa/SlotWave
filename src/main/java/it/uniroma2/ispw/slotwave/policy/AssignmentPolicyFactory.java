package it.uniroma2.ispw.slotwave.policy;

import it.uniroma2.ispw.slotwave.model.PolicyType;

public final class AssignmentPolicyFactory {
    private AssignmentPolicyFactory() {
    }

    public static AssignmentPolicy create(PolicyType type) {
        return switch (type) {
            case FIFO -> new FifoPolicy();
            case PRIORITY_SCORE -> new PriorityScorePolicy();
            case NEAREST_SLOT -> new NearestSlotPolicy();
        };
    }
}
