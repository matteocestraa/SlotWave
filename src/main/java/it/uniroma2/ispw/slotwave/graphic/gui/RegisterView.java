package it.uniroma2.ispw.slotwave.graphic.gui;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class RegisterView {
    private static final double CARD_WIDTH = 420;

    private final boolean organization;
    private final TextField organizationName = new TextField();
    private final TextField fullName = new TextField();
    private final TextField email = new TextField();
    private final PasswordInput password = new PasswordInput("Password");
    private final PasswordInput confirmation = new PasswordInput("Ripeti la password");
    private final PasswordHints hints = new PasswordHints(password, confirmation);
    private final Button registerButton = new Button();
    private final Hyperlink loginLink = new Hyperlink("Accedi");
    private final Hyperlink recoverLink = new Hyperlink("Recupera la password di questo account");
    private final Hyperlink switchLink;
    private final Label error = Ui.muted("");
    private final StackPane root;

    public RegisterView(boolean organization) {
        this.organization = organization;
        switchLink = new Hyperlink(organization ? "Vuoi solo prenotare? Crea un account utente" : "Sei una struttura? Registrala qui");
        organizationName.setPromptText("es. Biblioteca Comunale di Ferentino");
        fullName.setPromptText("Nome e cognome");
        email.setPromptText("nome@esempio.it");
        registerButton.setText(organization ? "Registra struttura" : "Crea account");
        registerButton.getStyleClass().add("primary");
        registerButton.setDefaultButton(true);
        registerButton.setMaxWidth(Double.MAX_VALUE);
        error.getStyleClass().add("error");
        showRecoverLink(false);
        VBox card = Ui.card();
        card.setMaxWidth(CARD_WIDTH);
        if (organization) {
            card.getChildren().addAll(Ui.title("Registra la tua struttura"),
                    Ui.muted("Crei la struttura e il suo account amministratore: potrai aggiungere risorse, slot e regole della lista d'attesa."),
                    new Label("Nome della struttura"), organizationName, Ui.subtitle("Amministratore"));
        } else {
            card.getChildren().addAll(Ui.title("Crea un account"), Ui.muted("Puoi usare qualsiasi indirizzo email."));
        }
        card.getChildren().addAll(new Label("Nome e cognome"), fullName, new Label("Email"), email,
                new Label("Password"), password.getRoot(), hints.getStrength(),
                new Label("Conferma password"), confirmation.getRoot(), hints.getMatch(),
                registerButton, error, recoverLink, new HBox(4, Ui.muted("Hai gia' un account?"), loginLink), switchLink);
        root = new StackPane(card);
        root.getStyleClass().add("page");
        StackPane.setAlignment(card, Pos.CENTER);
    }

    public Parent getRoot() {
        return root;
    }

    public boolean isOrganization() {
        return organization;
    }

    public TextField getOrganizationName() {
        return organizationName;
    }

    public Hyperlink getSwitchLink() {
        return switchLink;
    }

    public TextField getFullName() {
        return fullName;
    }

    public TextField getEmail() {
        return email;
    }

    public PasswordInput getPassword() {
        return password;
    }

    public PasswordInput getConfirmation() {
        return confirmation;
    }

    public Button getRegisterButton() {
        return registerButton;
    }

    public Hyperlink getLoginLink() {
        return loginLink;
    }

    public Hyperlink getRecoverLink() {
        return recoverLink;
    }

    public final void showRecoverLink(boolean visible) {
        recoverLink.setVisible(visible);
        recoverLink.setManaged(visible);
    }

    public void showError(String message) {
        error.setText(message);
    }
}
