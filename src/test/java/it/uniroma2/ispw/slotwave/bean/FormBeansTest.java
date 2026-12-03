package it.uniroma2.ispw.slotwave.bean;

import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.mail.ConsoleMailService;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Responsible: Matteo Cestra
class FormBeansTest {
    private static final LocalTime NINE = LocalTime.of(9, 0);

    @Test
    void newSlotFormRejectsMissingOrInconsistentValues() throws InvalidInputException {
        NewSlotBean bean = new NewSlotBean();
        assertThrows(InvalidInputException.class, () -> bean.setResourceId(" "));
        assertThrows(InvalidInputException.class, () -> bean.setDate(null));
        assertThrows(InvalidInputException.class, () -> bean.setTimes(NINE, NINE));
        assertThrows(InvalidInputException.class, () -> bean.setTimes(null, NINE));
        assertThrows(InvalidInputException.class, () -> bean.setCapacity(0));

        bean.setResourceId("r1");
        bean.setDate(LocalDate.of(2026, 12, 2));
        bean.setTimes(NINE, NINE.plusHours(2));
        bean.setCapacity(3);
        assertEquals("r1", bean.getResourceId());
        assertEquals(NINE.plusHours(2), bean.getEndTime());
        assertEquals(3, bean.getCapacity());
    }

    @Test
    void policyAndSearchFormsRejectInvalidValues() throws InvalidInputException {
        PolicyBean policy = new PolicyBean();
        assertThrows(InvalidInputException.class, () -> policy.setResourceId(null));
        assertThrows(InvalidInputException.class, () -> policy.setPolicyType(null));
        assertThrows(InvalidInputException.class, () -> policy.setConfirmationWindowMinutes(0));
        assertThrows(InvalidInputException.class, () -> policy.setConfirmationWindowMinutes(PolicyBean.MAX_WINDOW_MINUTES + 1));

        SearchBean search = new SearchBean();
        assertThrows(InvalidInputException.class, () -> search.setResourceId(""));
        assertThrows(InvalidInputException.class, () -> search.setDate(null));
        search.setResourceId("r1");
        search.setDate(LocalDate.of(2026, 12, 2));
        assertEquals("r1", search.getResourceId());
    }

    @Test
    void consoleMailServicePrintsRecipientSubjectAndBody() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        new ConsoleMailService(new PrintStream(buffer, true, StandardCharsets.UTF_8)).send("a@test.it", "Oggetto", "Testo");
        String printed = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(printed.contains("a@test.it") && printed.contains("Oggetto") && printed.contains("Testo"));
    }
}
