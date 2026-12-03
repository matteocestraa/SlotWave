package it.uniroma2.ispw.slotwave.graphic.gui;

import it.uniroma2.ispw.slotwave.bean.NewResourceBean;
import it.uniroma2.ispw.slotwave.bean.NewSlotBean;
import it.uniroma2.ispw.slotwave.bean.PolicyBean;
import it.uniroma2.ispw.slotwave.bean.ResourceBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.controller.application.ConfigurePolicyController;
import it.uniroma2.ispw.slotwave.controller.application.ConfigureResourcesController;
import it.uniroma2.ispw.slotwave.exception.AuthenticationException;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.exception.NotFoundException;
import it.uniroma2.ispw.slotwave.util.Formats;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AdminGraphicController {
    private final AdminView view;
    private final UserBean admin;
    private final ConfigureResourcesController resourcesController = new ConfigureResourcesController();
    private final ConfigurePolicyController policyController = new ConfigurePolicyController();
    private final List<ResourceBean> resources = new ArrayList<>();

    public AdminGraphicController(AdminView view, GuiNavigator navigator) {
        this.view = view;
        this.admin = navigator.getSession();
        view.getResources().getSelectionModel().selectedIndexProperty().addListener((obs, old, idx) -> showResource());
        view.getAddResourceButton().setOnAction(e -> addResource());
        view.getAddSlotButton().setOnAction(e -> addSlot());
        view.getSavePolicyButton().setOnAction(e -> savePolicy());
        reloadResources(0);
        reloadLogs();
    }

    private void reloadResources(int select) {
        try {
            resources.clear();
            resources.addAll(resourcesController.listResources(admin));
            view.getResources().getItems().setAll(resources.stream()
                    .map(r -> r.name() + "\n" + r.type() + " - " + r.policyLabel())
                    .toList());
            if (!resources.isEmpty()) {
                view.getResources().getSelectionModel().select(Math.min(select, resources.size() - 1));
            }
        } catch (AuthenticationException e) {
            Ui.error(e.getMessage());
        }
    }

    private void showResource() {
        Optional<ResourceBean> r = selected();
        if (r.isEmpty()) {
            return;
        }
        try {
            PolicyBean policy = policyController.getPolicy(admin, r.get().id());
            view.showPolicy(r.get().name(), policy.getPolicyType(), policy.getConfirmationWindowMinutes());
            view.getSlots().getItems().setAll(resourcesController.listUpcomingSlots(admin, r.get().id()).stream()
                    .map(s -> Formats.window(s.start(), s.end()) + "    prenotati " + (s.capacity() - s.residual()) + "/" + s.capacity()
                            + "    in attesa " + s.waitlistSize())
                    .toList());
        } catch (AuthenticationException | NotFoundException e) {
            Ui.error(e.getMessage());
        }
    }

    private void addResource() {
        try {
            NewResourceBean bean = new NewResourceBean();
            bean.setName(view.getResourceName().getText());
            bean.setType(view.getResourceType().getText());
            resourcesController.createResource(admin, bean);
            view.getResourceName().clear();
            view.getResourceType().clear();
            reloadResources(view.getResources().getSelectionModel().getSelectedIndex());
        } catch (InvalidInputException | AuthenticationException e) {
            Ui.error(e.getMessage());
        }
    }

    private void addSlot() {
        Optional<ResourceBean> r = selected();
        if (r.isEmpty()) {
            Ui.info("Seleziona una risorsa");
            return;
        }
        try {
            NewSlotBean bean = new NewSlotBean();
            bean.setResourceId(r.get().id());
            bean.setDate(view.getSlotDay().getValue());
            bean.setTimes(parseTime(view.getSlotStart().getText()), parseTime(view.getSlotEnd().getText()));
            bean.setCapacity(view.getSlotCapacity().getValue());
            resourcesController.createSlot(admin, bean);
            showResource();
        } catch (InvalidInputException | AuthenticationException | NotFoundException e) {
            Ui.error(e.getMessage());
        }
    }

    private void savePolicy() {
        Optional<ResourceBean> r = selected();
        if (r.isEmpty()) {
            Ui.info("Seleziona una risorsa");
            return;
        }
        try {
            PolicyBean bean = new PolicyBean();
            bean.setResourceId(r.get().id());
            bean.setPolicyType(view.getSelectedPolicy());
            bean.setConfirmationWindowMinutes(view.getWindowMinutes().getValue());
            policyController.savePolicy(admin, bean);
            Ui.info("Policy salvata per " + r.get().name());
            reloadResources(view.getResources().getSelectionModel().getSelectedIndex());
        } catch (InvalidInputException | AuthenticationException | NotFoundException e) {
            Ui.error(e.getMessage());
        }
    }

    private void reloadLogs() {
        try {
            view.getLogs().getItems().setAll(policyController.listUnassigned(admin).stream()
                    .map(l -> Formats.dateTime(l.loggedAt()) + "    " + l.resourceName()
                            + (l.slotStart() == null ? "" : ", slot " + Formats.dateTime(l.slotStart())) + "    " + l.reason())
                    .toList());
        } catch (AuthenticationException e) {
            Ui.error(e.getMessage());
        }
    }

    private Optional<ResourceBean> selected() {
        int i = view.getResources().getSelectionModel().getSelectedIndex();
        return i < 0 || i >= resources.size() ? Optional.empty() : Optional.of(resources.get(i));
    }

    private static LocalTime parseTime(String text) throws InvalidInputException {
        try {
            return LocalTime.parse(text.trim(), Formats.TIME_FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Orario non valido: usa il formato HH:mm", e);
        }
    }
}
