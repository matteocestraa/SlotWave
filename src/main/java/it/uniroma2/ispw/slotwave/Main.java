package it.uniroma2.ispw.slotwave;

import it.uniroma2.ispw.slotwave.config.AppConfig;
import it.uniroma2.ispw.slotwave.config.AppContext;
import it.uniroma2.ispw.slotwave.config.DataSeeder;
import it.uniroma2.ispw.slotwave.config.RunMode;
import it.uniroma2.ispw.slotwave.config.UiType;
import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.dao.file.FileDAOFactory;
import it.uniroma2.ispw.slotwave.dao.jdbc.JdbcConnectionProvider;
import it.uniroma2.ispw.slotwave.dao.jdbc.JdbcDAOFactory;
import it.uniroma2.ispw.slotwave.dao.memory.InMemoryDAOFactory;
import it.uniroma2.ispw.slotwave.exception.DAOException;
import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.graphic.cli.CliApplication;
import it.uniroma2.ispw.slotwave.graphic.gui.GuiLauncher;
import it.uniroma2.ispw.slotwave.mail.ConsoleMailService;
import it.uniroma2.ispw.slotwave.mail.MailService;
import it.uniroma2.ispw.slotwave.mail.SmtpMailService;
import it.uniroma2.ispw.slotwave.util.StandardStreams;

import java.time.Clock;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    private Main() {
    }

    public static void main(String[] args) {
        try {
            AppConfig config = new AppConfig(args);
            DAOFactory factory = createFactory(config);
            Clock clock = Clock.systemDefaultZone();
            DataSeeder.seedIfEmpty(factory, clock);
            AppContext.init(factory, clock, createMailService(config));
            if (config.getUi() == UiType.CLI) {
                new CliApplication(System.in, StandardStreams.output()).run();
            } else {
                GuiLauncher.launch(args);
            }
        } catch (InvalidInputException e) {
            LOGGER.log(Level.SEVERE, "Invalid configuration: {0}", e.getMessage());
        } catch (DAOException e) {
            LOGGER.log(Level.SEVERE, "Persistence layer unavailable", e);
        }
    }

    private static MailService createMailService(AppConfig config) throws InvalidInputException {
        if (config.isSmtpMailEnabled()) {
            LOGGER.info("Emails are sent through SMTP");
            return new SmtpMailService(config.getSmtpSettings());
        }
        LOGGER.info("No SMTP server configured: emails are printed on the console");
        return new ConsoleMailService(StandardStreams.output());
    }

    private static DAOFactory createFactory(AppConfig config) throws InvalidInputException {
        if (config.getMode() == RunMode.DEMO) {
            LOGGER.info("Demo version: data are kept in memory only");
            return new InMemoryDAOFactory();
        }
        return switch (config.getPersistence()) {
            case JDBC -> new JdbcDAOFactory(new JdbcConnectionProvider(config.getDbUrl(), config.getDbUser(), config.getDbSecret()));
            case FILE -> new FileDAOFactory(config.getDataFolder());
        };
    }
}
