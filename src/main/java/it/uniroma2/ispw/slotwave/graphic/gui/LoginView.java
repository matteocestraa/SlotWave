package it.uniroma2.ispw.slotwave.graphic.gui;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class LoginView {
    private static final double CARD_WIDTH = 380;

    private final TextField email = new TextField();
    private final PasswordInput password = new PasswordInput("Password");
    private final Hyperlink forgotLink = new Hyperlink("Password dimenticata?");
    private final Hyperlink registerLink = new Hyperlink("Registrati");
    private final Hyperlink organizationLink = new Hyperlink("Registrala qui");
    private final Button loginButton = new Button("Accedi");
    private final Label error = Ui.muted("");
    private final StackPane root;

    public LoginView() {
        email.setPromptText("nome@esempio.it");
        loginButton.getStyleClass().add("primary");
        loginButton.setDefaultButton(true);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        error.getStyleClass().add("error");
        VBox card = Ui.card();
        card.setMaxWidth(CARD_WIDTH);
        card.getChildren().addAll(Ui.title("SlotWave"), Ui.muted("Prenota uno slot, alla lista d'attesa pensiamo noi."),
                new Label("Email"), email, new Label("Password"), password.getRoot(), forgotLink, loginButton, error,
                new HBox(4, Ui.muted("Non hai un account?"), registerLink),
                new HBox(4, Ui.muted("Sei una struttura?"), organizationLink));
        root = new StackPane(card);
        root.getStyleClass().add("page");
        StackPane.setAlignment(card, Pos.CENTER);
    }

    public Parent getRoot() {
        return root;
    }

    public TextField getEmail() {
        return email;
    }

    public PasswordInput getPassword() {
        return password;
    }

    public Hyperlink getForgotLink() {
        return forgotLink;
    }

    public Hyperlink getRegisterLink() {
        return registerLink;
    }

    public Hyperlink getOrganizationLink() {
        return organizationLink;
    }

    public Button getLoginButton() {
        return loginButton;
    }

    public void showError(String message) {
        error.setText(message);
    }
}
