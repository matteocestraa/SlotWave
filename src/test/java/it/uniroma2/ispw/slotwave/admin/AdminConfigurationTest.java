package it.uniroma2.ispw.slotwave.admin;

import it.uniroma2.ispw.slotwave.TestFixtures;
import it.uniroma2.ispw.slotwave.TestFixtures.MovableClock;
import it.uniroma2.ispw.slotwave.bean.NewSlotBean;
import it.uniroma2.ispw.slotwave.bean.PolicyBean;
import it.uniroma2.ispw.slotwave.bean.ReservationOutcomeBean;
import it.uniroma2.ispw.slotwave.bean.UnassignedLogBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.controller.application.CancelBookingController;
import it.uniroma2.ispw.slotwave.controller.application.ConfigurePolicyController;
import it.uniroma2.ispw.slotwave.controller.application.ConfigureResourcesController;
import it.uniroma2.ispw.slotwave.controller.application.ReserveSlotController;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.exception.AuthenticationException;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.model.PolicyType;
import it.uniroma2.ispw.slotwave.model.Resource;
import it.uniroma2.ispw.slotwave.model.Tenant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Responsible: Matteo Cestra
class AdminConfigurationTest {
    private static final LocalDate TOMORROW = TestFixtures.NOW.toLocalDate().plusDays(1);

    private DAOFactory factory;
    private final UserBean admin = new UserBean("adm", "admin@test.it", "Admin", true, "t1");
    private final UserBean otherAdmin = new UserBean("adm2", "admin2@test.it", "Admin 2", true, "t2");
    private final UserBean anna = new UserBean("anna", "anna@test.it", "Anna", false, null);

    @BeforeEach
    void setUp() {
        factory = TestFixtures.initContext(new MovableClock());
        factory.getTenantDAO().save(new Tenant("t2", "CityCar"));
        TestFixtures.resource(factory, PolicyType.FIFO, 30);
        TestFixtures.user(factory, "anna", 0);
    }

    private static NewSlotBean slotForm(String resourceId, LocalDate date, int fromHour, int toHour) throws InvalidInputException {
        NewSlotBean bean = new NewSlotBean();
        bean.setResourceId(resourceId);
        bean.setDate(date);
        bean.setTimes(LocalTime.of(fromHour, 0), LocalTime.of(toHour, 0));
        bean.setCapacity(2);
        return bean;
    }

    @Test
    void adminCreatesSlotsOnlyInTheFutureAndWithoutOverlaps() throws Exception {
        ConfigureResourcesController controller = new ConfigureResourcesController();
        controller.createSlot(admin, slotForm("r1", TOMORROW, 9, 11));

        NewSlotBean overlapping = slotForm("r1", TOMORROW, 10, 12);
        assertThrows(InvalidInputException.class, () -> controller.createSlot(admin, overlapping));
        NewSlotBean past = slotForm("r1", TestFixtures.NOW.toLocalDate().minusDays(1), 9, 11);
        assertThrows(InvalidInputException.class, () -> controller.createSlot(admin, past));

        controller.createSlot(admin, slotForm("r1", TOMORROW, 11, 13));
        assertEquals(2, controller.listUpcomingSlots(admin, "r1").size());
        assertEquals("Biblioteca", controller.listResources(admin).get(0).tenantName());
    }

    @Test
    void resourcesOfAnotherTenantAndUsersWithoutAdminRightsAreRejected() throws Exception {
        ConfigureResourcesController resources = new ConfigureResourcesController();
        ConfigurePolicyController policies = new ConfigurePolicyController();
        NewSlotBean form = slotForm("r1", TOMORROW, 9, 11);
        NewSlotBean missing = slotForm("nope", TOMORROW, 9, 11);

        assertThrows(AuthenticationException.class, () -> resources.listResources(anna));
        assertThrows(AuthenticationException.class, () -> resources.createSlot(otherAdmin, form));
        assertThrows(NotFoundException.class, () -> resources.createSlot(admin, missing));
        assertThrows(AuthenticationException.class, () -> policies.getPolicy(otherAdmin, "r1"));
        assertThrows(AuthenticationException.class, () -> policies.listUnassigned(null));
    }

    @Test
    void savedPolicyIsReadBackAndUnassignedPlacesAreListed() throws Exception {
        ConfigurePolicyController controller = new ConfigurePolicyController();
        PolicyBean policy = controller.getPolicy(admin, "r1");
        assertEquals(PolicyType.FIFO, policy.getPolicyType());

        policy.setPolicyType(PolicyType.PRIORITY_SCORE);
        policy.setConfirmationWindowMinutes(45);
        controller.savePolicy(admin, policy);
        Resource stored = factory.getResourceDAO().findById("r1").orElseThrow();
        assertEquals(PolicyType.PRIORITY_SCORE, stored.getPolicyType());
        assertEquals(45, stored.getConfirmationWindowMinutes());

        TestFixtures.slot(factory, "s1", 24, 1);
        ReservationOutcomeBean booked = new ReserveSlotController().reserve(anna, "s1");
        new CancelBookingController().cancel(anna, booked.referenceId());
        List<UnassignedLogBean> log = controller.listUnassigned(admin);
        assertEquals(1, log.size());
        assertEquals("Sala A", log.get(0).resourceName());
    }
}
