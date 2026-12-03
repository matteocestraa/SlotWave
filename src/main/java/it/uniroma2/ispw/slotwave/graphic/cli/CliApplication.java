package it.uniroma2.ispw.slotwave.graphic.cli;

import it.uniroma2.ispw.slotwave.bean.UserBean;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.notification.NotificationObserver;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Optional;

public class CliApplication {
    private final CliIO io;

    public CliApplication(InputStream in, PrintStream out) {
        this.io = new CliIO(in, out);
    }

    public void run() {
        io.title("SlotWave - prenota uno slot, alla lista d'attesa pensiamo noi");
        if (!io.hidesSecrets()) {
            io.println("(Nota: questo terminale non permette di nascondere la password mentre la digiti.)");
        }
        while (true) {
            Optional<UserBean> user = new CliAccountMenu(io).show();
            if (user.isEmpty()) {
                io.println("Arrivederci.");
                return;
            }
            NotificationObserver observer = n -> {
                if (n.getUserId().equals(user.get().id())) {
                    io.println("[notification] " + n.getMessage());
                }
            };
            AppContext.get().getNotificationCenter().attach(observer);
            try {
                if (user.get().admin()) {
                    new CliAdminMenu(io, user.get()).show();
                } else {
                    new CliUserMenu(io, user.get()).show();
                }
            } finally {
                AppContext.get().getNotificationCenter().detach(observer);
            }
        }
    }
}
