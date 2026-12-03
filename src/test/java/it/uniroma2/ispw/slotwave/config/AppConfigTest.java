package it.uniroma2.ispw.slotwave.config;

import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.mail.SmtpSettings;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Responsible: Matteo Cestra
class AppConfigTest {
    @Test
    void commandLineArgumentsOverrideTheDefaults() throws InvalidInputException {
        AppConfig config = new AppConfig("--mode=full", "--persistence=file", "--ui=cli", "--file.folder=/tmp/sw",
                "--db.url=jdbc:mysql://db:3306/x", "--db.user=u", "--db.password=p", "--mail.mode=console");

        assertEquals(RunMode.FULL, config.getMode());
        assertEquals(PersistenceType.FILE, config.getPersistence());
        assertEquals(UiType.CLI, config.getUi());
        assertEquals(Path.of("/tmp/sw"), config.getDataFolder());
        assertEquals("jdbc:mysql://db:3306/x", config.getDbUrl());
        assertEquals("u", config.getDbUser());
        assertEquals("p", config.getDbSecret());
        assertFalse(config.isSmtpMailEnabled());
    }

    @Test
    void malformedArgumentsAndUnknownValuesAreRejected() throws InvalidInputException {
        assertThrows(InvalidInputException.class, () -> new AppConfig("mode=full"));
        assertThrows(InvalidInputException.class, () -> new AppConfig("--mode"));

        AppConfig config = new AppConfig("--mode=test", "--persistence=cloud", "--ui=web", "--mail.mode=fax");
        assertThrows(InvalidInputException.class, config::getMode);
        assertThrows(InvalidInputException.class, config::getPersistence);
        assertThrows(InvalidInputException.class, config::getUi);
        assertThrows(InvalidInputException.class, config::isSmtpMailEnabled);
    }

    @Test
    void smtpSettingsAreReadAndValidated() throws InvalidInputException {
        AppConfig config = new AppConfig("--mail.mode=smtp", "--mail.smtp.host=smtp.test.it", "--mail.smtp.port=465",
                "--mail.smtp.user=me@test.it", "--mail.from=noreply@test.it", "--mail.smtp.password=abcd efgh");
        assertTrue(config.isSmtpMailEnabled());
        SmtpSettings smtp = config.getSmtpSettings();
        assertEquals("smtp.test.it", smtp.host());
        assertEquals(465, smtp.port());
        assertEquals("noreply@test.it", smtp.from());

        AppConfig noHost = new AppConfig("--mail.smtp.host= ", "--mail.smtp.password=x");
        assertThrows(InvalidInputException.class, noHost::getSmtpSettings);

        AppConfig badPort = new AppConfig("--mail.smtp.host=h", "--mail.smtp.user=u", "--mail.smtp.port=abc",
                "--mail.smtp.password=x");
        assertThrows(InvalidInputException.class, badPort::getSmtpSettings);
    }
}
