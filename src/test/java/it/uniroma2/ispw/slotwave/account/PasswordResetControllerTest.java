package it.uniroma2.ispw.slotwave.account;

import it.uniroma2.ispw.slotwave.TestFixtures.MovableClock;
import it.uniroma2.ispw.slotwave.bean.CredentialsBean;
import it.uniroma2.ispw.slotwave.bean.NewPasswordBean;
import it.uniroma2.ispw.slotwave.bean.ResetRequestBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.config.PasswordResetRegistry;
import it.uniroma2.ispw.slotwave.controller.application.LoginController;
import it.uniroma2.ispw.slotwave.controller.application.PasswordResetController;
import it.uniroma2.ispw.slotwave.controller.application.RegistrationController;
import it.uniroma2.ispw.slotwave.dao.memory.InMemoryDAOFactory;
import it.uniroma2.ispw.slotwave.exception.AuthenticationException;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.InvalidResetCodeException;
import it.uniroma2.ispw.slotwave.exception.MailDeliveryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Responsible: Matteo Cestra
class PasswordResetControllerTest {
    private static final String EMAIL = "giulia@gmail.com";
    private static final String OLD_LOGIN_VALUE = "vecchia123";
    private static final String NEW_LOGIN_VALUE = "nuova4567";

    private MovableClock clock;
    private RecordingMailService mail;
    private final PasswordResetController controller = new PasswordResetController();

    @BeforeEach
    void setUp() throws Exception {
        clock = new MovableClock();
        mail = new RecordingMailService();
        AppContext.init(new InMemoryDAOFactory(), clock, mail);
        new RegistrationController().register(RegistrationControllerTest.form("Giulia Neri", EMAIL, OLD_LOGIN_VALUE));
        mail.sent().clear();
    }

    private void request(String email) throws InvalidInputException, MailDeliveryException {
        ResetRequestBean bean = new ResetRequestBean();
        bean.setEmail(email);
        controller.requestReset(bean);
    }

    private static NewPasswordBean newPassword(String code) throws InvalidInputException {
        NewPasswordBean bean = new NewPasswordBean();
        bean.setEmail(EMAIL);
        bean.setCode(code);
        bean.setPassword(NEW_LOGIN_VALUE.toCharArray(), NEW_LOGIN_VALUE.toCharArray());
        return bean;
    }

    private static void login(String password) throws InvalidInputException, AuthenticationException {
        CredentialsBean credentials = new CredentialsBean();
        credentials.setEmail(EMAIL);
        credentials.setPassword(password.toCharArray());
        new LoginController().login(credentials);
    }

    private static String wrong(String code) {
        return "000000".equals(code) ? "111111" : "000000";
    }

    @Test
    void emailedCodeReplacesThePasswordAndCannotBeReused() throws Exception {
        request("  Giulia@Gmail.com ");
        assertEquals(EMAIL, mail.sent().get(0).to());
        String code = mail.lastCode();

        controller.resetPassword(newPassword(code));

        login(NEW_LOGIN_VALUE);
        assertThrows(AuthenticationException.class, () -> login(OLD_LOGIN_VALUE));
        assertEquals(2, mail.sent().size());
        NewPasswordBean reuse = newPassword(code);
        InvalidResetCodeException e = assertThrows(InvalidResetCodeException.class, () -> controller.resetPassword(reuse));
        assertTrue(e.isRestartRequired());
    }

    @Test
    void wrongCodesUseUpTheAttemptsAndAnExpiredCodeIsRejected() throws Exception {
        request(EMAIL);
        String code = mail.lastCode();
        for (int i = 1; i < PasswordResetRegistry.MAX_ATTEMPTS; i++) {
            NewPasswordBean attempt = newPassword(wrong(code));
            assertFalse(assertThrows(InvalidResetCodeException.class, () -> controller.resetPassword(attempt)).isRestartRequired());
        }
        NewPasswordBean last = newPassword(wrong(code));
        assertTrue(assertThrows(InvalidResetCodeException.class, () -> controller.resetPassword(last)).isRestartRequired());
        NewPasswordBean lateRight = newPassword(code);
        assertTrue(assertThrows(InvalidResetCodeException.class, () -> controller.resetPassword(lateRight)).isRestartRequired());

        request(EMAIL);
        NewPasswordBean expired = newPassword(mail.lastCode());
        clock.advance(PasswordResetRegistry.VALIDITY.plus(Duration.ofSeconds(1)));
        assertTrue(assertThrows(InvalidResetCodeException.class, () -> controller.resetPassword(expired)).isRestartRequired());
        login(OLD_LOGIN_VALUE);
    }

    @Test
    void unknownEmailSendsNothingAndAFailedDeliveryRevokesTheCode() throws Exception {
        request("nessuno@libero.it");
        assertTrue(mail.sent().isEmpty());

        mail.setFailing(true);
        assertThrows(MailDeliveryException.class, () -> request(EMAIL));
        NewPasswordBean guess = newPassword("123456");
        assertTrue(assertThrows(InvalidResetCodeException.class, () -> controller.resetPassword(guess)).isRestartRequired());
        login(OLD_LOGIN_VALUE);
    }
}
