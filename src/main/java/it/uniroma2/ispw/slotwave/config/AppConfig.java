package it.uniroma2.ispw.slotwave.config;

import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.mail.SmtpSettings;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

public class AppConfig {
    private static final String MODE = "mode";
    private static final String PERSISTENCE = "persistence";
    private static final String UI = "ui";
    private static final String SMTP_SECRET_ENV = "SLOTWAVE_SMTP_PASSWORD";
    private static final String LOCAL_FILE = "slotwave.local.properties";

    private final Properties props = new Properties();

    public AppConfig(String... args) throws InvalidInputException {
        try (InputStream in = AppConfig.class.getResourceAsStream("/slotwave.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new InvalidInputException("Cannot read slotwave.properties", e);
        }
        Path local = Path.of(System.getProperty("user.dir"), LOCAL_FILE);
        if (Files.isRegularFile(local)) {
            try (InputStream in = Files.newInputStream(local)) {
                props.load(in);
            } catch (IOException e) {
                throw new InvalidInputException("Cannot read " + LOCAL_FILE, e);
            }
        }
        for (String arg : args) {
            if (!arg.startsWith("--") || !arg.contains("=")) {
                throw new InvalidInputException("Unknown argument " + arg + " (expected --key=value)");
            }
            int eq = arg.indexOf('=');
            props.setProperty(arg.substring(2, eq), arg.substring(eq + 1));
        }
    }

    public RunMode getMode() throws InvalidInputException {
        return parse(RunMode.class, MODE, "demo");
    }

    public PersistenceType getPersistence() throws InvalidInputException {
        return parse(PersistenceType.class, PERSISTENCE, "jdbc");
    }

    public UiType getUi() throws InvalidInputException {
        return parse(UiType.class, UI, "gui");
    }

    public String getDbUrl() {
        return props.getProperty("db.url", "jdbc:mysql://localhost:3306/slotwave");
    }

    public String getDbUser() {
        return props.getProperty("db.user", "slotwave");
    }

    public String getDbSecret() {
        return props.getProperty("db.password", "");
    }

    public boolean isSmtpMailEnabled() throws InvalidInputException {
        String value = props.getProperty("mail.mode", "console").trim().toLowerCase(Locale.ROOT);
        if (!"console".equals(value) && !"smtp".equals(value)) {
            throw new InvalidInputException("Invalid value '" + value + "' for mail.mode (console or smtp)");
        }
        return "smtp".equals(value);
    }

    public SmtpSettings getSmtpSettings() throws InvalidInputException {
        String host = required("mail.smtp.host");
        String user = required("mail.smtp.user");
        String secret = System.getenv(SMTP_SECRET_ENV);
        if (secret == null || secret.isBlank()) {
            secret = props.getProperty("mail.smtp.password", "");
        }
        secret = secret.replace(" ", "");
        if (secret.isBlank()) {
            throw new InvalidInputException("Set the SMTP password in the environment variable " + SMTP_SECRET_ENV + " or in " + LOCAL_FILE);
        }
        int port;
        try {
            port = Integer.parseInt(props.getProperty("mail.smtp.port", "587").trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("mail.smtp.port must be a number", e);
        }
        return new SmtpSettings(host, port, user, secret, props.getProperty("mail.from", user).trim());
    }

    private String required(String key) throws InvalidInputException {
        String value = props.getProperty(key, "").trim();
        if (value.isEmpty()) {
            throw new InvalidInputException("Missing " + key + " in slotwave.properties (needed by mail.mode=smtp)");
        }
        return value;
    }

    public Path getDataFolder() {
        return Path.of(props.getProperty("file.folder", System.getProperty("user.home") + "/.slotwave"));
    }

    private <E extends Enum<E>> E parse(Class<E> type, String key, String fallback) throws InvalidInputException {
        String value = props.getProperty(key, fallback).trim().toUpperCase(Locale.ROOT);
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException e) {
            throw new InvalidInputException("Invalid value '" + value + "' for " + key, e);
        }
    }
}
