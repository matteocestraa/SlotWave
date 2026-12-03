package it.uniroma2.ispw.slotwave.graphic.gui;

import it.uniroma2.ispw.slotwave.bean.RegistrationBean;
import it.uniroma2.ispw.slotwave.bean.TenantRegistrationBean;
import it.uniroma2.ispw.slotwave.controller.application.RegistrationController;
import it.uniroma2.ispw.slotwave.exception.EmailAlreadyRegisteredException;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.TenantNameTakenException;

import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RegisterGraphicController {
    private static final Logger LOGGER = Logger.getLogger(RegisterGraphicController.class.getName());

    private final RegisterView view;
    private final GuiNavigator navigator;

    public RegisterGraphicController(RegisterView view, GuiNavigator navigator) {
        this.view = view;
        this.navigator = navigator;
        view.getRegisterButton().setOnAction(e -> register());
        view.getLoginLink().setOnAction(e -> navigator.showLogin(view.getEmail().getText()));
        view.getRecoverLink().setOnAction(e -> navigator.showPasswordReset(view.getEmail().getText()));
        view.getSwitchLink().setOnAction(e -> navigator.showRegister(!view.isOrganization()));
    }

    private void register() {
        view.showError("");
        view.showRecoverLink(false);
        RegistrationBean data = view.isOrganization() ? new TenantRegistrationBean() : new RegistrationBean();
        char[] password = view.getPassword().getPassword();
        char[] confirmation = view.getConfirmation().getPassword();
        try {
            if (data instanceof TenantRegistrationBean tenant) {
                tenant.setOrganizationName(view.getOrganizationName().getText());
            }
            data.setFullName(view.getFullName().getText());
            data.setEmail(view.getEmail().getText());
            data.setPassword(password, confirmation);
        } catch (InvalidInputException e) {
            view.showError(e.getMessage());
            return;
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
        }
        Ui.runInBackground(view.getRegisterButton(), () -> data instanceof TenantRegistrationBean tenant
                        ? new RegistrationController().registerTenant(tenant)
                        : new RegistrationController().register(data),
                navigator::login, this::onFailure);
    }

    private void onFailure(Exception e) {
        if (e instanceof EmailAlreadyRegisteredException) {
            view.showError(e.getMessage());
            view.showRecoverLink(true);
        } else if (e instanceof TenantNameTakenException) {
            view.showError(e.getMessage());
            view.getOrganizationName().requestFocus();
        } else {
            LOGGER.log(Level.SEVERE, "Sign-up failed", e);
            view.showError("Registrazione non riuscita, riprova piu' tardi");
        }
    }
}
