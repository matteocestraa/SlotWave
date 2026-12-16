package it.uniroma2.ispw.slotwave.graphic.gui;

import it.uniroma2.ispw.slotwave.exception.DAOException;
import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.util.logging.Level;
import java.util.logging.Logger;

public class SlotWaveFxApp extends Application {
    private static final Logger LOGGER = Logger.getLogger(SlotWaveFxApp.class.getName());
    private static final double WIDTH = 1100;
    private static final double HEIGHT = 720;

    @Override
    public void start(Stage stage) {
        Thread.currentThread().setUncaughtExceptionHandler(SlotWaveFxApp::onUnexpectedError);
        stage.setTitle("SlotWave");
        stage.setWidth(WIDTH);
        stage.setHeight(HEIGHT);
        new GuiNavigator(stage).showLogin();
        stage.show();
    }

    private static void onUnexpectedError(Thread thread, Throwable error) {
        LOGGER.log(Level.SEVERE, error, () -> "Unexpected error on " + thread.getName());
        String message = error instanceof DAOException
                ? "Impossibile accedere ai dati: riprova piu' tardi"
                : "Si e' verificato un errore imprevisto";
        new Alert(Alert.AlertType.ERROR, message, ButtonType.OK).show();
    }
}
