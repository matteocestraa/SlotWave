package it.uniroma2.ispw.slotwave.account;

import it.uniroma2.ispw.slotwave.exception.MailDeliveryException;
import it.uniroma2.ispw.slotwave.mail.MailService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Responsible: Matteo Cestra
final class RecordingMailService implements MailService {
    record Mail(String to, String subject, String body) {
    }

    private static final Pattern CODE = Pattern.compile("\\b(\\d{6})\\b");

    private final List<Mail> sent = new ArrayList<>();
    private boolean failing;

    @Override
    public void send(String to, String subject, String body) throws MailDeliveryException {
        if (failing) {
            throw new MailDeliveryException("SMTP non raggiungibile", new IOException("simulated"));
        }
        sent.add(new Mail(to, subject, body));
    }

    void setFailing(boolean failing) {
        this.failing = failing;
    }

    List<Mail> sent() {
        return sent;
    }

    String lastCode() {
        Matcher m = CODE.matcher(sent.get(sent.size() - 1).body());
        if (!m.find()) {
            throw new IllegalStateException("No code in the last email");
        }
        return m.group(1);
    }
}
