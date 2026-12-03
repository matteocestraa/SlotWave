package it.uniroma2.ispw.slotwave.mail;

import java.io.PrintStream;

public class ConsoleMailService implements MailService {
    private static final String LINE = "-".repeat(60);

    private final PrintStream out;

    public ConsoleMailService(PrintStream out) {
        this.out = out;
    }

    @Override
    public void send(String to, String subject, String body) {
        synchronized (out) {
            out.println();
            out.println(LINE);
            out.println("EMAIL SIMULATA (nessun server SMTP configurato)");
            out.println("A:       " + to);
            out.println("Oggetto: " + subject);
            out.println(LINE);
            out.println(body);
            out.println(LINE);
            out.flush();
        }
    }
}
