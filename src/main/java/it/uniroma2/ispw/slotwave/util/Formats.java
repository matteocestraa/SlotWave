package it.uniroma2.ispw.slotwave.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Formats {
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ITALY);
    public static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm", Locale.ITALY);
    public static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("EEE dd/MM/yyyy HH:mm", Locale.ITALY);

    private Formats() {
    }

    public static String date(LocalDate d) {
        return DATE_FORMAT.format(d);
    }

    public static String time(LocalDateTime t) {
        return TIME_FORMAT.format(t);
    }

    public static String dateTime(LocalDateTime t) {
        return DATE_TIME_FORMAT.format(t);
    }

    public static String window(LocalDateTime start, LocalDateTime end) {
        return dateTime(start) + " - " + time(end);
    }
}
