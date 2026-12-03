package it.uniroma2.ispw.slotwave.graphic.cli;

import it.uniroma2.ispw.slotwave.util.Formats;

import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class CliIO {
    private final BufferedReader in;
    private final PrintStream out;
    private final Console console;

    public CliIO(InputStream in, PrintStream out) {
        this.in = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.out = out;
        this.console = in == System.in ? System.console() : null;
    }

    public char[] askSecret(String prompt) {
        if (console != null) {
            char[] typed = console.readPassword("%s ", prompt);
            return typed == null ? new char[0] : typed;
        }
        return ask(prompt).toCharArray();
    }

    public boolean hidesSecrets() {
        return console != null;
    }

    public void println(String text) {
        out.println(text);
    }

    public void title(String text) {
        out.println();
        out.println("=== " + text + " ===");
    }

    public void error(String text) {
        out.println("! " + text);
    }

    public Optional<String> readLine(String prompt) {
        out.print(prompt + " ");
        out.flush();
        try {
            return Optional.ofNullable(in.readLine()).map(String::trim);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public String ask(String prompt) {
        return readLine(prompt).orElse("");
    }

    public <T> int choose(String prompt, List<T> items, Function<T, String> label) {
        if (items.isEmpty()) {
            println("(niente da mostrare)");
            return -1;
        }
        for (int i = 0; i < items.size(); i++) {
            println(String.format("%2d) %s", i + 1, label.apply(items.get(i))));
        }
        println(" 0) Indietro");
        while (true) {
            Optional<String> line = readLine(prompt);
            if (line.isEmpty()) {
                return -1;
            }
            Optional<Integer> n = parseInt(line.get());
            if (n.isPresent() && n.get() >= 0 && n.get() <= items.size()) {
                return n.get() - 1;
            }
            error("Digita un numero tra 0 e " + items.size());
        }
    }

    public Optional<Integer> askInt(String prompt) {
        return parseInt(ask(prompt));
    }

    public Optional<LocalDate> askDate(String prompt) {
        try {
            return Optional.of(LocalDate.parse(ask(prompt + " (dd/MM/yyyy)"), Formats.DATE_FORMAT));
        } catch (DateTimeParseException e) {
            error("Data non valida");
            return Optional.empty();
        }
    }

    public Optional<LocalTime> askTime(String prompt) {
        try {
            return Optional.of(LocalTime.parse(ask(prompt + " (HH:mm)"), Formats.TIME_FORMAT));
        } catch (DateTimeParseException e) {
            error("Orario non valido");
            return Optional.empty();
        }
    }

    public boolean confirm(String question) {
        return ask(question + " [s/N]").equalsIgnoreCase("s");
    }

    private static Optional<Integer> parseInt(String s) {
        try {
            return Optional.of(Integer.parseInt(s.trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
