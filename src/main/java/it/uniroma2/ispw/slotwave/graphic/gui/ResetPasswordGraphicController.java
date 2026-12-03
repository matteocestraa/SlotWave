package it.uniroma2.ispw.slotwave.graphic.gui;

import it.uniroma2.ispw.slotwave.bean.NewPasswordBean;
import it.uniroma2.ispw.slotwave.bean.ResetRequestBean;
import it.uniroma2.ispw.slotwave.controller.application.PasswordResetController;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.InvalidResetCodeException;
import it.uniroma2.ispw.slotwave.exception.MailDeliveryException;

import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ResetPasswordGraphicController {
    private static final Logger LOGGER = Logger.getLogger(ResetPasswordGraphicController.class.getName());
    private static final String GENERIC_ERROR = "Operazione non riuscita, riprova piu' tardi";

    private final ResetPasswordView view;
    private final GuiNavigator navigator;
    private final PasswordResetController controller = new PasswordResetController();
    private String requestedEmail;

    public ResetPasswordGraphicController(ResetPasswordView view, GuiNavigator navigator, String prefillEmail) {
        this.view = view;
        this.navigator = navigator;
        if (prefillEmail != null) {
            view.getEmail().setText(prefillEmail.trim());
        }
        view.getSendButton().setOnAction(e -> sendCode());
        view.getResendLink().setOnAction(e -> sendCode());
        view.getResetButton().setOnAction(e -> resetPassword());
        view.getBackLink().setOnAction(e -> navigator.showLogin(view.getEmail().getText()));
    }

    private void sendCode() {
        view.showError("");
        ResetRequestBean request = new ResetRequestBean();
        try {
            request.setEmail(view.getEmail().getText());
        } catch (InvalidInputException e) {
            view.showRequestStep();
            view.showError(e.getMessage());
            return;
        }
        Ui.runInBackground(view.getSendButton(), () -> {
            controller.requestReset(request);
            return request.getEmail();
        }, email -> {
            requestedEmail = email;
            view.showCodeStep(email);
        }, this::onSendFailure);
    }

    private void onSendFailure(Exception e) {
        view.showRequestStep();
        if (e instanceof MailDeliveryException) {
            LOGGER.log(Level.WARNING, "Reset email not delivered", e);
            view.showError(e.getMessage());
        } else {
            LOGGER.log(Level.SEVERE, "Password reset request failed", e);
            view.showError(GENERIC_ERROR);
        }
    }

    private void resetPassword() {
        view.showError("");
        NewPasswordBean data = new NewPasswordBean();
        char[] password = view.getPassword().getPassword();
        char[] confirmation = view.getConfirmation().getPassword();
        try {
            data.setEmail(requestedEmail);
            data.setCode(view.getCode().getText());
            data.setPassword(password, confirmation);
        } catch (InvalidInputException e) {
            view.showError(e.getMessage());
            return;
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
        }
        Ui.runInBackground(view.getResetButton(), () -> {
            controller.resetPassword(data);
            return data.getEmail();
        }, email -> {
            Ui.info("Password aggiornata. Ora puoi accedere con la nuova password.");
            navigator.showLogin(email);
        }, this::onResetFailure);
    }

    private void onResetFailure(Exception e) {
        if (e instanceof InvalidResetCodeException invalid) {
            if (invalid.isRestartRequired()) {
                view.showRequestStep();
            } else {
                view.getCode().clear();
                view.getCode().requestFocus();
            }
            view.showError(invalid.getMessage());
        } else {
            LOGGER.log(Level.SEVERE, "Password reset failed", e);
            view.showError(GENERIC_ERROR);
        }
    }
}
