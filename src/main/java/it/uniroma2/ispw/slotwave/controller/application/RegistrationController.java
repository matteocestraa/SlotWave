package it.uniroma2.ispw.slotwave.controller.application;

import it.uniroma2.ispw.slotwave.bean.RegistrationBean;
import it.uniroma2.ispw.slotwave.bean.TenantRegistrationBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.dao.UserDAO;
import it.uniroma2.ispw.slotwave.exception.EmailAlreadyRegisteredException;
import it.uniroma2.ispw.slotwave.exception.MailDeliveryException;
import it.uniroma2.ispw.slotwave.exception.TenantNameTakenException;
import it.uniroma2.ispw.slotwave.model.Role;
import it.uniroma2.ispw.slotwave.model.Tenant;
import it.uniroma2.ispw.slotwave.model.User;
import it.uniroma2.ispw.slotwave.util.Ids;
import it.uniroma2.ispw.slotwave.util.PasswordHasher;

import java.util.logging.Level;
import java.util.logging.Logger;

public class RegistrationController {
    private static final Logger LOGGER = Logger.getLogger(RegistrationController.class.getName());
    private static final int NEW_USER_PRIORITY = 0;

    public UserBean register(RegistrationBean data) throws EmailAlreadyRegisteredException {
        try {
            UserDAO users = AppContext.get().getDaoFactory().getUserDAO();
            requireFreeEmail(users, data.getEmail());
            User user = new User(Ids.newId(), data.getEmail(), data.getFullName(), PasswordHasher.hash(data.getPassword()),
                    Role.USER, null, NEW_USER_PRIORITY);
            users.save(user);
            sendWelcome(user, "il tuo account SlotWave e' attivo: puoi accedere con l'email " + user.getEmail()
                    + " e prenotare gli slot delle strutture.");
            return BeanMapper.toBean(user);
        } finally {
            data.clearPassword();
        }
    }

    public UserBean registerTenant(TenantRegistrationBean data) throws EmailAlreadyRegisteredException, TenantNameTakenException {
        try {
            DAOFactory factory = AppContext.get().getDaoFactory();
            UserDAO users = factory.getUserDAO();
            requireFreeEmail(users, data.getEmail());
            boolean nameTaken = factory.getTenantDAO().findAll().stream()
                    .anyMatch(t -> t.getName().equalsIgnoreCase(data.getOrganizationName()));
            if (nameTaken) {
                throw new TenantNameTakenException(data.getOrganizationName());
            }
            Tenant tenant = new Tenant(Ids.newId(), data.getOrganizationName());
            User admin = new User(Ids.newId(), data.getEmail(), data.getFullName(), PasswordHasher.hash(data.getPassword()),
                    Role.ADMIN, tenant.getId(), NEW_USER_PRIORITY);
            factory.getTenantDAO().save(tenant);
            users.save(admin);
            sendWelcome(admin, "la struttura \"" + tenant.getName() + "\" e' stata registrata su SlotWave e tu ne sei l'amministratore."
                    + "\nAccedi con l'email " + admin.getEmail() + " per creare risorse e slot e scegliere le regole della lista d'attesa.");
            return BeanMapper.toBean(admin);
        } finally {
            data.clearPassword();
        }
    }

    private static void requireFreeEmail(UserDAO users, String email) throws EmailAlreadyRegisteredException {
        if (users.findByEmail(email).isPresent()) {
            throw new EmailAlreadyRegisteredException(email);
        }
    }

    private static void sendWelcome(User user, String text) {
        try {
            AppContext.get().getMailService().send(user.getEmail(), "Benvenuto su SlotWave",
                    "Ciao " + user.getFullName() + ",\n\n" + text + "\n\nSe non sei stato tu a registrarti, ignora questo messaggio.");
        } catch (MailDeliveryException e) {
            LOGGER.log(Level.WARNING, "Welcome email not delivered", e);
        }
    }
}
