package it.uniroma2.ispw.slotwave.graphic.gui;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class ResetPasswordView {
    private static final double CARD_WIDTH = 420;

    private final TextField email = new TextField();
    private final Button sendButton = new Button("Invia codice");
    private final VBox requestStep = new VBox(Ui.GAP);

    private final Label sentInfo = Ui.muted("");
    private final TextField code = new TextField();
    private final PasswordInput password = new PasswordInput("Nuova password");
    private final PasswordInput confirmation = new PasswordInput("Ripeti la nuova password");
    private final PasswordHints hints = new PasswordHints(password, confirmation);
    private final Button resetButton = new Button("Reimposta password");
    private final Hyperlink resendLink = new Hyperlink("Non hai ricevuto il codice? Invialo di nuovo");
    private final VBox codeStep = new VBox(Ui.GAP);

    private final Label error = Ui.muted("");
    private final Hyperlink backLink = new Hyperlink("Torna all'accesso");
    private final StackPane root;

    public ResetPasswordView() {
        email.setPromptText("nome@esempio.it");
        code.setPromptText("Codice di 6 cifre");
        for (Button b : new Button[] {sendButton, resetButton}) {
            b.getStyleClass().add("primary");
            b.setMaxWidth(Double.MAX_VALUE);
        }
        error.getStyleClass().add("error");
        requestStep.getChildren().addAll(Ui.muted("Inserisci l'email del tuo account: ti invieremo un codice per scegliere una nuova password."),
                new Label("Email"), email, sendButton);
        codeStep.getChildren().addAll(sentInfo, new Label("Codice"), code,
                new Label("Nuova password"), password.getRoot(), hints.getStrength(),
                new Label("Conferma nuova password"), confirmation.getRoot(), hints.getMatch(),
                resetButton, resendLink);
        VBox card = Ui.card();
        card.setMaxWidth(CARD_WIDTH);
        card.getChildren().addAll(Ui.title("Reimposta la password"), requestStep, codeStep, error, backLink);
        root = new StackPane(card);
        root.getStyleClass().add("page");
        StackPane.setAlignment(card, Pos.CENTER);
        showRequestStep();
    }

    public final void showRequestStep() {
        toggle(requestStep, true);
        toggle(codeStep, false);
        sendButton.setDefaultButton(true);
        resetButton.setDefaultButton(false);
        password.clear();
        confirmation.clear();
        code.clear();
    }

    public void showCodeStep(String sentTo) {
        sentInfo.setText("Se " + sentTo + " corrisponde a un account, ti abbiamo inviato un codice di 6 cifre. "
                + "Controlla anche lo spam. Il codice scade tra 15 minuti.");
        toggle(requestStep, false);
        toggle(codeStep, true);
        sendButton.setDefaultButton(false);
        resetButton.setDefaultButton(true);
        code.requestFocus();
    }

    public Parent getRoot() {
        return root;
    }

    public TextField getEmail() {
        return email;
    }

    public Button getSendButton() {
        return sendButton;
    }

    public TextField getCode() {
        return code;
    }

    public PasswordInput getPassword() {
        return password;
    }

    public PasswordInput getConfirmation() {
        return confirmation;
    }

    public Button getResetButton() {
        return resetButton;
    }

    public Hyperlink getResendLink() {
        return resendLink;
    }

    public Hyperlink getBackLink() {
        return backLink;
    }

    public void showError(String message) {
        error.setText(message);
    }

    private static void toggle(VBox box, boolean visible) {
        box.setVisible(visible);
        box.setManaged(visible);
    }
}
