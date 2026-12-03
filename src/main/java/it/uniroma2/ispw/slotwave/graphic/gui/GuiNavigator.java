package it.uniroma2.ispw.slotwave.graphic.gui;

import it.uniroma2.ispw.slotwave.bean.SlotBean;
import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.controller.application.NotificationsController;
import it.uniroma2.ispw.slotwave.notification.NotificationObserver;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Objects;

public class GuiNavigator {
    private final Stage stage;
    private final Scene scene;
    private UserBean session;
    private Button notificationsButton;
    private final NotificationObserver observer = n -> {
        if (session != null && n.getUserId().equals(session.id())) {
            Platform.runLater(this::refreshBadge);
        }
    };

    public GuiNavigator(Stage stage) {
        this.stage = stage;
        this.scene = new Scene(new VBox());
        URL css = Objects.requireNonNull(getClass().getResource("/gui/slotwave.css"), "slotwave.css missing");
        scene.getStylesheets().add(css.toExternalForm());
        stage.setScene(scene);
    }

    public void login(UserBean user) {
        session = user;
        AppContext.get().getNotificationCenter().attach(observer);
        if (user.admin()) {
            showAdmin();
        } else {
            showHome();
        }
    }

    public void logout() {
        AppContext.get().getNotificationCenter().detach(observer);
        session = null;
        showLogin();
    }

    public UserBean getSession() {
        return session;
    }

    public void showLogin() {
        showLogin(null);
    }

    public void showLogin(String email) {
        LoginView view = new LoginView();
        new LoginGraphicController(view, this).prefill(email);
        scene.setRoot(view.getRoot());
        stage.setTitle("SlotWave - Accedi");
    }

    public void showRegister(boolean organization) {
        RegisterView view = new RegisterView(organization);
        new RegisterGraphicController(view, this);
        scene.setRoot(view.getRoot());
        stage.setTitle(organization ? "SlotWave - Registra la tua struttura" : "SlotWave - Crea un account");
    }

    public void showPasswordReset(String email) {
        ResetPasswordView view = new ResetPasswordView();
        new ResetPasswordGraphicController(view, this, email);
        scene.setRoot(view.getRoot());
        stage.setTitle("SlotWave - Reimposta la password");
    }

    public void showHome() {
        HomeView view = new HomeView();
        new HomeGraphicController(view, this);
        setPage("Slot disponibili", view.getRoot());
    }

    public void showSlotDetail(SlotBean slot) {
        SlotDetailView view = new SlotDetailView();
        new SlotDetailGraphicController(view, this, slot);
        setPage("Dettaglio slot", view.getRoot());
    }

    public void showBookings() {
        BookingsView view = new BookingsView();
        new BookingsGraphicController(view, this);
        setPage("Le mie prenotazioni", view.getRoot());
    }

    public void showWaitlist() {
        WaitlistView view = new WaitlistView();
        new WaitlistGraphicController(view, this);
        setPage("La mia lista d'attesa", view.getRoot());
    }

    public void showNotifications() {
        NotificationsView view = new NotificationsView();
        new NotificationsGraphicController(view, this);
        setPage("Le mie notifiche", view.getRoot());
    }

    public void showAdmin() {
        AdminView view = new AdminView();
        new AdminGraphicController(view, this);
        setPage("Pannello Tenant", view.getRoot());
    }

    private void setPage(String title, Parent content) {
        BorderPane page = new BorderPane();
        page.getStyleClass().add("page");
        page.setTop(header(title));
        page.setCenter(content);
        BorderPane.setMargin(content, new Insets(Ui.GAP, 32, 24, 32));
        scene.setRoot(page);
        stage.setTitle("SlotWave - " + title);
    }

    private HBox header(String title) {
        Label logo = new Label("S");
        logo.getStyleClass().add("logo");
        VBox titles = new VBox(2, Ui.title(title), Ui.muted(session.fullName() + (session.admin() ? " - admin" : "")));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(Ui.GAP, logo, titles, spacer);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(20, 32, 12, 32));
        bar.getStyleClass().add("header");
        if (!session.admin()) {
            notificationsButton = navButton("Notifiche", this::showNotifications);
            bar.getChildren().addAll(navButton("Slot", this::showHome), navButton("Prenotazioni", this::showBookings),
                    navButton("Lista d'attesa", this::showWaitlist), notificationsButton);
            refreshBadge();
        }
        bar.getChildren().add(navButton("Esci", this::logout));
        return bar;
    }

    private void refreshBadge() {
        if (notificationsButton != null && session != null) {
            long unread = new NotificationsController().countUnread(session);
            notificationsButton.setText(unread > 0 ? "Notifiche (" + unread + ")" : "Notifiche");
        }
    }

    private static Button navButton(String text, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add("nav");
        b.setOnAction(e -> action.run());
        return b;
    }
}
