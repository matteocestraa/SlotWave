package it.uniroma2.ispw.slotwave.graphic.gui;

import javafx.application.Application;
import javafx.stage.Stage;

public class SlotWaveFxApp extends Application {
    private static final double WIDTH = 1100;
    private static final double HEIGHT = 720;

    @Override
    public void start(Stage stage) {
        stage.setTitle("SlotWave");
        stage.setWidth(WIDTH);
        stage.setHeight(HEIGHT);
        new GuiNavigator(stage).showLogin();
        stage.show();
    }
}
