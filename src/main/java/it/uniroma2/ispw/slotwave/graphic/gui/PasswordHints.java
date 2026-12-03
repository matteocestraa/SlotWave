package it.uniroma2.ispw.slotwave.graphic.gui;

import it.uniroma2.ispw.slotwave.bean.AccountRules;
import javafx.scene.control.Label;

import java.util.Arrays;

final class PasswordHints {
    private static final String OK = "hint-ok";

    private final Label strength = Ui.muted(AccountRules.STRENGTH_HINT);
    private final Label match = Ui.muted("");
    private final PasswordInput password;
    private final PasswordInput confirmation;

    PasswordHints(PasswordInput password, PasswordInput confirmation) {
        this.password = password;
        this.confirmation = confirmation;
        password.textProperty().addListener((obs, oldValue, newValue) -> refresh());
        confirmation.textProperty().addListener((obs, oldValue, newValue) -> refresh());
    }

    Label getStrength() {
        return strength;
    }

    Label getMatch() {
        return match;
    }

    private void refresh() {
        char[] pwd = password.getPassword();
        char[] confirm = confirmation.getPassword();
        try {
            setOk(strength, AccountRules.isStrong(pwd));
            strength.setText((AccountRules.isStrong(pwd) ? "✓ " : "") + AccountRules.STRENGTH_HINT);
            if (confirm.length == 0) {
                match.setText("");
            } else {
                boolean same = Arrays.equals(pwd, confirm);
                match.setText(same ? "✓ Le password coincidono" : "Le password non coincidono");
                setOk(match, same);
            }
        } finally {
            Arrays.fill(pwd, '\0');
            Arrays.fill(confirm, '\0');
        }
    }

    private static void setOk(Label label, boolean ok) {
        label.getStyleClass().remove(OK);
        if (ok) {
            label.getStyleClass().add(OK);
        }
    }
}
