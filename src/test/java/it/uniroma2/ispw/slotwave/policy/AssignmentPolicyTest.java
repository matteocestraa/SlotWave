package it.uniroma2.ispw.slotwave.policy;

import it.uniroma2.ispw.slotwave.exception.NoEligibleCandidateException;
import it.uniroma2.ispw.slotwave.model.PolicyType;
import it.uniroma2.ispw.slotwave.model.Slot;
import it.uniroma2.ispw.slotwave.model.WaitlistEntry;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Responsible: Matteo Cestra
class AssignmentPolicyTest {
    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 10, 9, 0);

    private final Slot freed = new Slot("s1", "r1", T0, T0.plusHours(2), 1);
    private final Slot later = new Slot("s2", "r1", T0.plusHours(3), T0.plusHours(5), 1);
    private final Slot muchLater = new Slot("s3", "r1", T0.plusDays(1), T0.plusDays(1).plusHours(2), 1);

    private static WaitlistCandidate candidate(String user, Slot slot, int minutesJoined, int priority) {
        WaitlistEntry e = new WaitlistEntry("e-" + user, user, slot.getId(), T0.minusDays(1).plusMinutes(minutesJoined));
        return new WaitlistCandidate(e, slot, priority);
    }

    @Test
    void fifoChoosesTheEarliestJoinOnTheFreedSlot() throws NoEligibleCandidateException {
        List<WaitlistCandidate> list = List.of(candidate("late", freed, 30, 0), candidate("early", freed, 5, 0),
                candidate("otherSlot", later, 1, 0));
        assertEquals("early", new FifoPolicy().selectNext(freed, list).entry().getUserId());
    }

    @Test
    void priorityScoreChoosesTheHighestScoreThenTheEarliestJoin() throws NoEligibleCandidateException {
        List<WaitlistCandidate> list = List.of(candidate("low", freed, 1, 10), candidate("highLate", freed, 40, 90),
                candidate("highEarly", freed, 20, 90));
        assertEquals("highEarly", new PriorityScorePolicy().selectNext(freed, list).entry().getUserId());
    }

    @Test
    void nearestSlotPrefersTheClosestWaitedSlotOfTheSameResource() throws NoEligibleCandidateException {
        List<WaitlistCandidate> list = List.of(candidate("tomorrow", muchLater, 1, 0), candidate("sameDay", later, 50, 0));
        assertEquals("sameDay", new NearestSlotPolicy().selectNext(freed, list).entry().getUserId());
    }

    @Test
    void sameSlotPoliciesThrowWhenNobodyWaitsForTheFreedSlot() {
        List<WaitlistCandidate> onlyOtherSlots = List.of(candidate("x", later, 1, 0));
        FifoPolicy fifo = new FifoPolicy();
        NoEligibleCandidateException e = assertThrows(NoEligibleCandidateException.class, () -> fifo.selectNext(freed, onlyOtherSlots));
        assertEquals("s1", e.getSlotId());
    }

    @Test
    void factoryReturnsTheStrategyOfEachType() {
        for (PolicyType type : PolicyType.values()) {
            assertEquals(type, AssignmentPolicyFactory.create(type).getType());
        }
    }
}
