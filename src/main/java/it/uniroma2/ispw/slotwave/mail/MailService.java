package it.uniroma2.ispw.slotwave.mail;

import it.uniroma2.ispw.slotwave.exception.MailDeliveryException;

public interface MailService {
    void send(String to, String subject, String body) throws MailDeliveryException;
}
