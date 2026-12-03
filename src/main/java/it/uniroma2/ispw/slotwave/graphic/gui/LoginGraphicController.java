package it.uniroma2.ispw.slotwave.graphic.gui;

import it.uniroma2.ispw.slotwave.bean.CredentialsBean;
import it.uniroma2.ispw.slotwave.controller.application.LoginController;
import it.uniroma2.ispw.slotwave.exception.AuthenticationException;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;

public class LoginGraphicController {
    private final LoginView view;
    private final GuiNavigator navigator;

    public LoginGraphicController(LoginView view, GuiNavigator navigator) {
        this.view = view;
        this.navigator = navigator;
        view.getLoginButton().setOnAction(e -> login());
        view.getForgotLink().setOnAction(e -> navigator.showPasswordReset(view.getEmail().getText()));
        view.getRegisterLink().setOnAction(e -> navigator.showRegister(false));
        view.getOrganizationLink().setOnAction(e -> navigator.showRegister(true));
    }

    public void prefill(String email) {
        if (email != null && !email.isBlank()) {
            view.getEmail().setText(email.trim());
            view.getPassword().requestFocus();
        }
    }

    private void login() {
        try {
            CredentialsBean credentials = new CredentialsBean();
            credentials.setEmail(view.getEmail().getText());
            credentials.setPassword(view.getPassword().getPassword());
            view.getPassword().clear();
            navigator.login(new LoginController().login(credentials));
        } catch (InvalidInputException | AuthenticationException e) {
            view.showError(e.getMessage());
        }
    }
}
