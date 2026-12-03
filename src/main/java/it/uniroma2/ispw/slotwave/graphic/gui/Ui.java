package it.uniroma2.ispw.slotwave.graphic.gui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class Ui {
    public static final double GAP = 12;

    private Ui() {
    }

    public static Label title(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("title");
        return l;
    }

    public static Label subtitle(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("subtitle");
        return l;
    }

    public static Label muted(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("muted");
        l.setWrapText(true);
        return l;
    }

    public static VBox card() {
        VBox box = new VBox(GAP);
        box.getStyleClass().add("card");
        box.setPadding(new Insets(18));
        return box;
    }

    public static Hyperlink link(String text, Runnable action) {
        Hyperlink link = new Hyperlink(text);
        link.setOnAction(e -> action.run());
        return link;
    }

    public static <T> void runInBackground(Node busy, Callable<T> work, Consumer<T> onSuccess, Consumer<Exception> onFailure) {
        busy.setDisable(true);
        Thread worker = new Thread(() -> {
            try {
                T result = work.call();
                Platform.runLater(() -> {
                    busy.setDisable(false);
                    onSuccess.accept(result);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    busy.setDisable(false);
                    onFailure.accept(e);
                });
            }
        }, "slotwave-background");
        worker.setDaemon(true);
        worker.start();
    }

    public static void info(String message) {
        new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK).showAndWait();
    }

    public static void error(String message) {
        new Alert(Alert.AlertType.ERROR, message, ButtonType.OK).showAndWait();
    }

    public static boolean confirm(String message) {
        return new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO)
                .showAndWait()
                .filter(ButtonType.YES::equals)
                .isPresent();
    }
}
