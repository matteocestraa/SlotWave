package it.uniroma2.ispw.slotwave.graphic.cli;

import it.uniroma2.ispw.slotwave.bean.AccountRules;
import it.uniroma2.ispw.slotwave.bean.CredentialsBean;
import it.uniroma2.ispw.slotwave.bean.NewPasswordBean;
import it.uniroma2.ispw.slotwave.bean.RegistrationBean;
import it.uniroma2.ispw.slotwave.bean.ResetRequestBean;
import it.uniroma2.ispw.slotwave.bean.TenantRegistrationBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.config.PasswordResetRegistry;
import it.uniroma2.ispw.slotwave.controller.application.LoginController;
import it.uniroma2.ispw.slotwave.controller.application.PasswordResetController;
import it.uniroma2.ispw.slotwave.controller.application.RegistrationController;
import it.uniroma2.ispw.slotwave.exception.AuthenticationException;
import it.uniroma2.ispw.slotwave.exception.EmailAlreadyRegisteredException;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.InvalidResetCodeException;
import it.uniroma2.ispw.slotwave.exception.MailDeliveryException;
import it.uniroma2.ispw.slotwave.exception.TenantNameTakenException;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

class CliAccountMenu {
    private static final List<String> MENU = List.of("Accedi", "Crea un account", "Password dimenticata", "Registra la tua struttura (account admin)");

    private final CliIO io;

    CliAccountMenu(CliIO io) {
        this.io = io;
    }

    Optional<UserBean> show() {
        while (true) {
            io.title("Benvenuto in SlotWave");
            int choice = io.choose("Scelta (0 = esci):", MENU, s -> s);
            if (choice < 0) {
                return Optional.empty();
            }
            Optional<UserBean> user = Optional.empty();
            switch (choice) {
                case 0 -> user = login();
                case 1 -> user = register();
                case 2 -> resetPassword();
                default -> user = registerOrganization();
            }
            if (user.isPresent()) {
                io.println("Benvenuto, " + user.get().fullName() + (user.get().admin() ? " (admin Tenant)" : ""));
                return user;
            }
        }
    }

    private Optional<UserBean> login() {
        io.title("Accedi");
        char[] password = new char[0];
        try {
            CredentialsBean credentials = new CredentialsBean();
            credentials.setEmail(io.ask("Email:"));
            password = io.askSecret("Password:");
            credentials.setPassword(password);
            return Optional.of(new LoginController().login(credentials));
        } catch (InvalidInputException | AuthenticationException e) {
            io.error(e.getMessage());
            return Optional.empty();
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private Optional<UserBean> register() {
        io.title("Crea un account");
        io.println("Password: " + AccountRules.STRENGTH_HINT.toLowerCase(Locale.ROOT) + ".");
        RegistrationBean data = new RegistrationBean();
        try {
            data.setFullName(io.ask("Nome e cognome:"));
            data.setEmail(io.ask("Email:"));
            askNewPassword(data::setPassword);
            return Optional.of(new RegistrationController().register(data));
        } catch (InvalidInputException e) {
            io.error(e.getMessage());
        } catch (EmailAlreadyRegisteredException e) {
            io.error(e.getMessage());
            if (io.confirm("Vuoi reimpostare la password di questo account?")) {
                resetPassword(e.getEmail());
            }
        }
        return Optional.empty();
    }

    private Optional<UserBean> registerOrganization() {
        io.title("Registra la tua struttura");
        io.println("Crei la struttura e il suo amministratore; poi potrai aggiungere risorse, slot e regole della lista d'attesa.");
        TenantRegistrationBean data = new TenantRegistrationBean();
        try {
            data.setOrganizationName(io.ask("Nome della struttura:"));
            data.setFullName(io.ask("Nome e cognome dell'amministratore:"));
            data.setEmail(io.ask("Email dell'amministratore:"));
            io.println("Password: " + AccountRules.STRENGTH_HINT.toLowerCase(Locale.ROOT) + ".");
            askNewPassword(data::setPassword);
            return Optional.of(new RegistrationController().registerTenant(data));
        } catch (InvalidInputException | EmailAlreadyRegisteredException | TenantNameTakenException e) {
            io.error(e.getMessage());
        }
        return Optional.empty();
    }

    private void resetPassword() {
        io.title("Reimposta la password");
        resetPassword(io.ask("Email del tuo account:"));
    }

    private void resetPassword(String email) {
        PasswordResetController controller = new PasswordResetController();
        ResetRequestBean request = new ResetRequestBean();
        try {
            request.setEmail(email);
            controller.requestReset(request);
        } catch (InvalidInputException | MailDeliveryException e) {
            io.error(e.getMessage());
            return;
        }
        io.println("Se " + request.getEmail() + " corrisponde a un account, ti abbiamo inviato un codice di 6 cifre (valido "
                + PasswordResetRegistry.VALIDITY.toMinutes() + " minuti).");
        while (true) {
            NewPasswordBean data = new NewPasswordBean();
            try {
                data.setEmail(request.getEmail());
                String code = io.ask("Codice (vuoto per annullare):");
                if (code.isEmpty()) {
                    return;
                }
                data.setCode(code);
                askNewPassword(data::setPassword);
                controller.resetPassword(data);
                io.println("Password aggiornata: ora puoi accedere con la nuova password.");
                return;
            } catch (InvalidInputException e) {
                io.error(e.getMessage());
            } catch (InvalidResetCodeException e) {
                io.error(e.getMessage());
                if (e.isRestartRequired()) {
                    return;
                }
            }
        }
    }

    @FunctionalInterface
    private interface PasswordSetter {
        void set(char[] password, char[] confirmation) throws InvalidInputException;
    }

    private void askNewPassword(PasswordSetter setter) throws InvalidInputException {
        char[] password = io.askSecret("Nuova password:");
        char[] confirmation = io.askSecret("Ripeti la password:");
        try {
            setter.set(password, confirmation);
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
        }
    }
}
