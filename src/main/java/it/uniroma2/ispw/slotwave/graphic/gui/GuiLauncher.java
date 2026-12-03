package it.uniroma2.ispw.slotwave.graphic.gui;

import javafx.application.Application;

public final class GuiLauncher {
    private GuiLauncher() {
    }

    public static void launch(String[] args) {
        Application.launch(SlotWaveFxApp.class, args);
    }
}
