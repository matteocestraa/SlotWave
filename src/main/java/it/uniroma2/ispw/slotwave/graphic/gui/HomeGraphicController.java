package it.uniroma2.ispw.slotwave.graphic.gui;

import it.uniroma2.ispw.slotwave.bean.ResourceBean;
import it.uniroma2.ispw.slotwave.bean.SearchBean;
import it.uniroma2.ispw.slotwave.bean.SlotBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.controller.application.SearchSlotsController;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.util.Formats;
import javafx.scene.input.MouseButton;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HomeGraphicController {
    private final HomeView view;
    private final GuiNavigator navigator;
    private final SearchSlotsController controller = new SearchSlotsController();
    private final List<ResourceBean> resources;
    private final List<SlotBean> shownSlots = new ArrayList<>();

    public HomeGraphicController(HomeView view, GuiNavigator navigator) {
        this.view = view;
        this.navigator = navigator;
        this.resources = controller.listResources();
        resources.forEach(r -> view.getResources().getItems().add(r.name() + " - " + r.tenantName()));
        if (!resources.isEmpty()) {
            view.getResources().getSelectionModel().selectFirst();
        }
        view.getDay().setValue(LocalDate.now(AppContext.get().getClock()).plusDays(1));
        view.getSearchButton().setOnAction(e -> search());
        view.getOpenButton().setOnAction(e -> openSelected());
        view.getSlots().setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                openSelected();
            }
        });
        search();
    }

    private void search() {
        int r = view.getResources().getSelectionModel().getSelectedIndex();
        try {
            SearchBean criteria = new SearchBean();
            criteria.setResourceId(r < 0 ? null : resources.get(r).id());
            criteria.setDate(view.getDay().getValue());
            shownSlots.clear();
            shownSlots.addAll(controller.searchSlots(criteria));
            view.getSlots().getItems().setAll(shownSlots.stream().map(HomeGraphicController::describe).toList());
            view.setResultTitle("3. Scegli lo slot - " + Formats.date(criteria.getDate()) + " (" + shownSlots.size() + " slot)");
        } catch (InvalidInputException | NotFoundException e) {
            Ui.error(e.getMessage());
        }
    }

    private void openSelected() {
        int i = view.getSlots().getSelectionModel().getSelectedIndex();
        if (i < 0) {
            Ui.info("Seleziona uno slot dalla lista");
            return;
        }
        navigator.showSlotDetail(shownSlots.get(i));
    }

    private static String describe(SlotBean s) {
        String state = s.isFull() ? "PIENO - " + s.waitlistSize() + " in attesa" : "LIBERO - " + s.residual() + "/" + s.capacity() + " posti";
        return Formats.time(s.start()) + " - " + Formats.time(s.end()) + "    " + s.resourceName() + "    [" + state + "]";
    }
}
