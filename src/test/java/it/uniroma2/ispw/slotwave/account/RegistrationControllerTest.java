package it.uniroma2.ispw.slotwave.account;

import it.uniroma2.ispw.slotwave.TestFixtures.MovableClock;
import it.uniroma2.ispw.slotwave.bean.CredentialsBean;
import it.uniroma2.ispw.slotwave.bean.RegistrationBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.controller.application.LoginController;
import it.uniroma2.ispw.slotwave.controller.application.RegistrationController;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.dao.memory.InMemoryDAOFactory;
import it.uniroma2.ispw.slotwave.exception.AuthenticationException;
import it.uniroma2.ispw.slotwave.exception.EmailAlreadyRegisteredException;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Responsible: Matteo Cestra
class RegistrationControllerTest {
    private DAOFactory factory;
    private RecordingMailService mail;

    @BeforeEach
    void setUp() {
        factory = new InMemoryDAOFactory();
        mail = new RecordingMailService();
        AppContext.init(factory, new MovableClock(), mail);
    }

    static RegistrationBean form(String name, String email, String password) throws InvalidInputException {
        RegistrationBean bean = new RegistrationBean();
        bean.setFullName(name);
        bean.setEmail(email);
        bean.setPassword(password.toCharArray(), password.toCharArray());
        return bean;
    }

    @Test
    void newAccountOnAnExternalDomainCanLogIn() throws Exception {
        UserBean created = new RegistrationController().register(form("  Giulia   Neri ", "Giulia.Neri@Outlook.COM", "segreta123"));

        assertEquals("giulia.neri@outlook.com", created.email());
        assertEquals("Giulia Neri", created.fullName());
        assertFalse(created.admin());
        assertEquals("giulia.neri@outlook.com", mail.sent().get(0).to());

        CredentialsBean credentials = new CredentialsBean();
        credentials.setEmail("giulia.neri@outlook.com");
        credentials.setPassword("segreta123".toCharArray());
        assertEquals(created.id(), new LoginController().login(credentials).id());
    }

    @Test
    void sameEmailCannotBeRegisteredTwiceWhateverTheCase() throws Exception {
        RegistrationController controller = new RegistrationController();
        controller.register(form("Giulia Neri", "giulia@gmail.com", "segreta123"));

        RegistrationBean again = form("Altra Giulia", "GIULIA@gmail.com", "altra12345");
        EmailAlreadyRegisteredException e = assertThrows(EmailAlreadyRegisteredException.class, () -> controller.register(again));

        assertEquals("giulia@gmail.com", e.getEmail());
        assertEquals(1, factory.getUserDAO().findAll().size());
    }

    @Test
    void invalidEmailsAndWeakOrMismatchedPasswordsAreRejectedBeforeTheController() {
        RegistrationBean bean = new RegistrationBean();
        assertThrows(InvalidInputException.class, () -> bean.setEmail("nome@dominio"));
        assertThrows(InvalidInputException.class, () -> bean.setEmail("nome..cognome@gmail.com"));
        assertThrows(InvalidInputException.class, () -> bean.setPassword("solelettere".toCharArray(), "solelettere".toCharArray()));
        assertThrows(InvalidInputException.class, () -> bean.setPassword("ab1".toCharArray(), "ab1".toCharArray()));
        assertThrows(InvalidInputException.class, () -> bean.setPassword("segreta123".toCharArray(), "segreta124".toCharArray()));
        assertThrows(AuthenticationException.class, () -> {
            CredentialsBean credentials = new CredentialsBean();
            credentials.setEmail("nessuno@gmail.com");
            credentials.setPassword("segreta123".toCharArray());
            new LoginController().login(credentials);
        });
    }
}
