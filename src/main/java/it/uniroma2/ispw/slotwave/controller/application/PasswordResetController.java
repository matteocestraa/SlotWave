package it.uniroma2.ispw.slotwave.controller.application;

import it.uniroma2.ispw.slotwave.bean.NewPasswordBean;
import it.uniroma2.ispw.slotwave.bean.ResetRequestBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.config.PasswordResetRegistry;
import it.uniroma2.ispw.slotwave.dao.UserDAO;
import it.uniroma2.ispw.slotwave.exception.InvalidResetCodeException;
import it.uniroma2.ispw.slotwave.exception.MailDeliveryException;
import it.uniroma2.ispw.slotwave.mail.MailService;
import it.uniroma2.ispw.slotwave.model.User;
import it.uniroma2.ispw.slotwave.util.PasswordHasher;

import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PasswordResetController {
    private static final Logger LOGGER = Logger.getLogger(PasswordResetController.class.getName());

    public void requestReset(ResetRequestBean request) throws MailDeliveryException {
        AppContext ctx = AppContext.get();
        Optional<User> user = ctx.getDaoFactory().getUserDAO().findByEmail(request.getEmail());
        if (user.isEmpty()) {
            LOGGER.fine("Password reset requested for an unknown email");
            return;
        }
        PasswordResetRegistry registry = ctx.getPasswordResetRegistry();
        String code = registry.issue(request.getEmail(), user.get().getId());
        try {
            ctx.getMailService().send(request.getEmail(), "SlotWave - codice per reimpostare la password",
                    "Ciao " + user.get().getFullName() + ",\n\nil tuo codice per reimpostare la password e': " + code
                            + "\n\nVale " + PasswordResetRegistry.VALIDITY.toMinutes() + " minuti e puo' essere usato una sola volta."
                            + "\nSe non hai chiesto tu il reset, ignora questa email: la tua password resta invariata.");
        } catch (MailDeliveryException e) {
            registry.revoke(request.getEmail());
            throw e;
        }
    }

    public void resetPassword(NewPasswordBean data) throws InvalidResetCodeException {
        try {
            AppContext ctx = AppContext.get();
            String userId = ctx.getPasswordResetRegistry().verifyAndConsume(data.getEmail(), data.getCode());
            UserDAO users = ctx.getDaoFactory().getUserDAO();
            User user = users.findById(userId)
                    .orElseThrow(() -> new InvalidResetCodeException("L'account non esiste piu'", true));
            users.save(user.withPasswordHash(PasswordHasher.hash(data.getPassword())));
            notifyChange(ctx.getMailService(), user);
        } finally {
            data.clearPassword();
        }
    }

    private static void notifyChange(MailService mail, User user) {
        try {
            mail.send(user.getEmail(), "SlotWave - password modificata",
                    "Ciao " + user.getFullName() + ",\n\nla password del tuo account SlotWave e' stata appena modificata."
                            + "\nSe non sei stato tu, reimposta subito la password dalla schermata di accesso.");
        } catch (MailDeliveryException e) {
            LOGGER.log(Level.WARNING, "Password-change notice not delivered", e);
        }
    }
}
