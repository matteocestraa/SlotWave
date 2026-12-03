package it.uniroma2.ispw.slotwave.account;

import it.uniroma2.ispw.slotwave.TestFixtures.MovableClock;
import it.uniroma2.ispw.slotwave.bean.NewResourceBean;
import it.uniroma2.ispw.slotwave.bean.ResourceBean;
import it.uniroma2.ispw.slotwave.bean.TenantRegistrationBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.controller.application.ConfigureResourcesController;
import it.uniroma2.ispw.slotwave.controller.application.RegistrationController;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.dao.memory.InMemoryDAOFactory;
import it.uniroma2.ispw.slotwave.exception.EmailAlreadyRegisteredException;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.TenantNameTakenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Responsible: Matteo Cestra
class TenantRegistrationTest {
    private static final String LOGIN_VALUE = "struttura123";

    private DAOFactory factory;
    private final RegistrationController controller = new RegistrationController();

    @BeforeEach
    void setUp() {
        factory = new InMemoryDAOFactory();
        AppContext.init(factory, new MovableClock(), new RecordingMailService());
    }

    private static TenantRegistrationBean form(String organization, String email) throws InvalidInputException {
        TenantRegistrationBean bean = new TenantRegistrationBean();
        bean.setOrganizationName(organization);
        bean.setFullName("Responsabile " + organization);
        bean.setEmail(email);
        bean.setPassword(LOGIN_VALUE.toCharArray(), LOGIN_VALUE.toCharArray());
        return bean;
    }

    private static String newResource(UserBean admin, String name) throws Exception {
        NewResourceBean data = new NewResourceBean();
        data.setName(name);
        data.setType("Sala studio");
        return new ConfigureResourcesController().createResource(admin, data);
    }

    @Test
    void newOrganisationGetsAnAdminWhoManagesOnlyItsOwnResources() throws Exception {
        UserBean gym = controller.registerTenant(form("  Palestra   Ferentino ", "info@palestraferentino.it"));
        UserBean library = controller.registerTenant(form("Biblioteca Frosinone", "biblioteca@gmail.com"));

        assertTrue(gym.admin());
        assertEquals("Palestra Ferentino", factory.getTenantDAO().findById(gym.tenantId()).orElseThrow().getName());
        newResource(gym, "Sala pesi");
        newResource(library, "Sala lettura");

        List<ResourceBean> gymResources = new ConfigureResourcesController().listResources(gym);
        assertEquals(1, gymResources.size());
        assertEquals("Sala pesi", gymResources.get(0).name());
        assertEquals("Palestra Ferentino", gymResources.get(0).tenantName());
    }

    @Test
    void organisationNamesAreUniqueIgnoringCase() throws Exception {
        controller.registerTenant(form("Palestra Ferentino", "info@palestraferentino.it"));
        TenantRegistrationBean copy = form("PALESTRA ferentino", "altro@gmail.com");

        assertThrows(TenantNameTakenException.class, () -> controller.registerTenant(copy));
        assertEquals(1, factory.getTenantDAO().findAll().size());
        assertTrue(factory.getUserDAO().findByEmail("altro@gmail.com").isEmpty());
    }

    @Test
    void anEmailAlreadyUsedByAUserCannotBecomeAnAdminAndNothingIsSaved() throws Exception {
        controller.register(RegistrationControllerTest.form("Giulia Neri", "giulia@gmail.com", "segreta123"));
        TenantRegistrationBean request = form("Ludoteca Giulia", "Giulia@Gmail.com");

        assertThrows(EmailAlreadyRegisteredException.class, () -> controller.registerTenant(request));
        assertTrue(factory.getTenantDAO().findAll().isEmpty());
        assertThrows(InvalidInputException.class, () -> new TenantRegistrationBean().setOrganizationName(" x "));
    }
}
