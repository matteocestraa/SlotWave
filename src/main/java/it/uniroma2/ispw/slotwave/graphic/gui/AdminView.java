package it.uniroma2.ispw.slotwave.graphic.gui;

import it.uniroma2.ispw.slotwave.bean.PolicyBean;
import it.uniroma2.ispw.slotwave.model.PolicyType;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;

public class AdminView {
    private static final String PRIMARY = "primary";
    private static final int MAX_CAPACITY = 500;
    private static final double LIST_WIDTH = 330;

    private final ListView<String> resources = new ListView<>();
    private final ListView<String> slots = new ListView<>();
    private final TextField resourceName = new TextField();
    private final TextField resourceType = new TextField();
    private final Button addResourceButton = new Button("Aggiungi risorsa");
    private final DatePicker slotDay = new DatePicker();
    private final TextField slotStart = new TextField();
    private final TextField slotEnd = new TextField();
    private final Spinner<Integer> slotCapacity = new Spinner<>(1, MAX_CAPACITY, 1);
    private final Button addSlotButton = new Button("Aggiungi slot");
    private final ToggleGroup policyGroup = new ToggleGroup();
    private final Map<PolicyType, RadioButton> policyButtons = new EnumMap<>(PolicyType.class);
    private final Spinner<Integer> windowMinutes = new Spinner<>(1, PolicyBean.MAX_WINDOW_MINUTES, 30);
    private final Label policyResource = Ui.subtitle("");
    private final Button savePolicyButton = new Button("Salva policy");
    private final ListView<String> logs = new ListView<>();
    private final HBox root;

    public AdminView() {
        resources.setPrefWidth(LIST_WIDTH);
        VBox left = Ui.card();
        VBox.setVgrow(resources, Priority.ALWAYS);
        left.getChildren().addAll(Ui.subtitle("1. Scegli la risorsa"), resources);
        slotStart.setPromptText("09:00");
        slotEnd.setPromptText("11:00");
        windowMinutes.setEditable(true);
        slotCapacity.setEditable(true);
        addResourceButton.getStyleClass().add(PRIMARY);
        addSlotButton.getStyleClass().add(PRIMARY);
        savePolicyButton.getStyleClass().add(PRIMARY);
        TabPane tabs = new TabPane(new Tab("Risorse e slot", resourcesTab()), new Tab("Policy waitlist", policyTab()),
                new Tab("Log slot non assegnati", logTab()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getSelectionModel().select(1);
        HBox.setHgrow(tabs, Priority.ALWAYS);
        root = new HBox(Ui.GAP * 2, left, tabs);
    }

    private VBox resourcesTab() {
        GridPane newResource = new GridPane();
        newResource.setHgap(Ui.GAP);
        newResource.setVgap(Ui.GAP);
        newResource.addRow(0, new Label("Nome"), resourceName, new Label("Tipo"), resourceType, addResourceButton);
        GridPane newSlot = new GridPane();
        newSlot.setHgap(Ui.GAP);
        newSlot.setVgap(Ui.GAP);
        newSlot.addRow(0, new Label("Giorno"), slotDay, new Label("Inizio"), slotStart);
        newSlot.addRow(1, new Label("Capienza"), slotCapacity, new Label("Fine"), slotEnd, addSlotButton);
        VBox box = Ui.card();
        VBox.setVgrow(slots, Priority.ALWAYS);
        box.getChildren().addAll(Ui.subtitle("Prossimi slot della risorsa"), slots, Ui.subtitle("Nuovo slot"), newSlot,
                Ui.subtitle("Nuova risorsa"), newResource);
        return box;
    }

    private VBox policyTab() {
        VBox box = Ui.card();
        box.getChildren().add(policyResource);
        for (PolicyType type : PolicyType.values()) {
            RadioButton rb = new RadioButton(type.getLabel());
            rb.setToggleGroup(policyGroup);
            rb.setUserData(type);
            policyButtons.put(type, rb);
            box.getChildren().addAll(rb, Ui.muted(type.getDescription()));
        }
        box.getChildren().addAll(Ui.subtitle("Finestra di conferma dell'offerta (minuti)"), windowMinutes,
                Ui.muted("Allo scadere l'offerta passa a EXPIRED e si seleziona il candidato successivo."), savePolicyButton);
        return box;
    }

    private VBox logTab() {
        VBox box = Ui.card();
        VBox.setVgrow(logs, Priority.ALWAYS);
        box.getChildren().addAll(Ui.subtitle("Posti liberati senza candidati idonei"), logs);
        return box;
    }

    public void showPolicy(String resourceName, PolicyType type, int minutes) {
        policyResource.setText("2. Criterio di assegnazione - " + resourceName);
        policyButtons.get(type).setSelected(true);
        windowMinutes.getValueFactory().setValue(minutes);
    }

    public PolicyType getSelectedPolicy() {
        return policyGroup.getSelectedToggle() == null ? null : (PolicyType) policyGroup.getSelectedToggle().getUserData();
    }

    public Parent getRoot() {
        return root;
    }

    public ListView<String> getResources() {
        return resources;
    }

    public ListView<String> getSlots() {
        return slots;
    }

    public TextField getResourceName() {
        return resourceName;
    }

    public TextField getResourceType() {
        return resourceType;
    }

    public Button getAddResourceButton() {
        return addResourceButton;
    }

    public DatePicker getSlotDay() {
        return slotDay;
    }

    public TextField getSlotStart() {
        return slotStart;
    }

    public TextField getSlotEnd() {
        return slotEnd;
    }

    public Spinner<Integer> getSlotCapacity() {
        return slotCapacity;
    }

    public Button getAddSlotButton() {
        return addSlotButton;
    }

    public Spinner<Integer> getWindowMinutes() {
        return windowMinutes;
    }

    public Button getSavePolicyButton() {
        return savePolicyButton;
    }

    public ListView<String> getLogs() {
        return logs;
    }
}
