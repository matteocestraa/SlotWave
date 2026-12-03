package it.uniroma2.ispw.slotwave.graphic.gui;

import javafx.beans.property.StringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.SVGPath;

public final class PasswordInput {
    private static final String EYE = "M12 5C6.5 5 2.7 9.1 1.5 12c1.2 2.9 5 7 10.5 7s9.3-4.1 10.5-7C21.3 9.1 17.5 5 12 5z"
            + "M12 16.5a4.5 4.5 0 1 1 0-9 4.5 4.5 0 0 1 0 9zM12 9.5a2.5 2.5 0 1 0 0 5 2.5 2.5 0 0 0 0-5z";
    private static final String SLASH = "M3.4 2 2 3.4 20.6 22 22 20.6z";
    private static final String SHOW = "Mostra password";
    private static final String HIDE = "Nascondi password";

    private final PasswordField hidden = new PasswordField();
    private final TextField plain = new TextField();
    private final Button toggle = new Button();
    private final Tooltip tooltip = new Tooltip(SHOW);
    private final StackPane root;
    private boolean shown;

    public PasswordInput(String prompt) {
        hidden.setPromptText(prompt);
        plain.setPromptText(prompt);
        plain.textProperty().bindBidirectional(hidden.textProperty());
        toggle.getStyleClass().add("eye-toggle");
        toggle.setCursor(Cursor.HAND);
        toggle.setFocusTraversable(false);
        toggle.setTooltip(tooltip);
        toggle.setOnAction(e -> setShown(!shown));
        root = new StackPane(hidden, plain, toggle);
        root.getStyleClass().add("password-input");
        StackPane.setAlignment(toggle, Pos.CENTER_RIGHT);
        StackPane.setMargin(toggle, new Insets(0, 4, 0, 0));
        show(hidden, true);
        show(plain, false);
        updateIcon();
    }

    public void setShown(boolean value) {
        if (value == shown) {
            return;
        }
        TextField from = value ? hidden : plain;
        TextField to = value ? plain : hidden;
        int caret = from.getCaretPosition();
        boolean hadFocus = from.isFocused() || toggle.isFocused();
        shown = value;
        show(to, true);
        show(from, false);
        updateIcon();
        if (hadFocus) {
            to.requestFocus();
        }
        to.positionCaret(caret);
    }

    public boolean isShown() {
        return shown;
    }

    public Node getRoot() {
        return root;
    }

    public char[] getPassword() {
        return hidden.getText().toCharArray();
    }

    public StringProperty textProperty() {
        return hidden.textProperty();
    }

    public void clear() {
        hidden.clear();
        setShown(false);
    }

    public void requestFocus() {
        (shown ? plain : hidden).requestFocus();
    }

    private void updateIcon() {
        SVGPath eye = new SVGPath();
        eye.setContent(EYE);
        eye.setFillRule(FillRule.EVEN_ODD);
        eye.getStyleClass().add("eye-icon");
        Group icon = new Group(eye);
        if (shown) {
            SVGPath slash = new SVGPath();
            slash.setContent(SLASH);
            slash.getStyleClass().add("eye-icon");
            icon.getChildren().add(slash);
        }
        toggle.setGraphic(icon);
        tooltip.setText(shown ? HIDE : SHOW);
        toggle.setAccessibleText(shown ? HIDE : SHOW);
    }

    private static void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }
}
