package it.uniroma2.ispw.slotwave.graphic.gui;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class HomeView {
    private static final double LEFT_WIDTH = 320;

    private final ComboBox<String> resources = new ComboBox<>();
    private final DatePicker day = new DatePicker();
    private final Button searchButton = new Button("Cerca");
    private final ListView<String> slots = new ListView<>();
    private final Button openButton = new Button("Apri slot");
    private final Label resultTitle = Ui.subtitle("Slot");
    private final HBox root;

    public HomeView() {
        resources.setMaxWidth(Double.MAX_VALUE);
        day.setMaxWidth(Double.MAX_VALUE);
        searchButton.getStyleClass().add("primary");
        searchButton.setMaxWidth(Double.MAX_VALUE);
        openButton.getStyleClass().add("primary");
        VBox left = Ui.card();
        left.setPrefWidth(LEFT_WIDTH);
        left.getChildren().addAll(Ui.subtitle("1. Scegli la struttura"), resources, Ui.subtitle("2. Scegli il giorno"), day, searchButton,
                Ui.muted("Se uno slot e' pieno puoi entrare in lista d'attesa: alla prima cancellazione il posto viene riassegnato automaticamente."));
        VBox right = Ui.card();
        VBox.setVgrow(slots, Priority.ALWAYS);
        right.getChildren().addAll(resultTitle, slots, openButton);
        HBox.setHgrow(right, Priority.ALWAYS);
        root = new HBox(Ui.GAP * 2, left, right);
    }

    public Parent getRoot() {
        return root;
    }

    public ComboBox<String> getResources() {
        return resources;
    }

    public DatePicker getDay() {
        return day;
    }

    public Button getSearchButton() {
        return searchButton;
    }

    public ListView<String> getSlots() {
        return slots;
    }

    public Button getOpenButton() {
        return openButton;
    }

    public void setResultTitle(String text) {
        resultTitle.setText(text);
    }
}
