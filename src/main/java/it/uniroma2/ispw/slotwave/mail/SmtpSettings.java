package it.uniroma2.ispw.slotwave.mail;

public record SmtpSettings(String host, int port, String user, String secret, String from) {
}
