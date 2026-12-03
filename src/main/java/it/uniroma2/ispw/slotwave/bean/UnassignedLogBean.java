package it.uniroma2.ispw.slotwave.bean;

import java.time.LocalDateTime;

public record UnassignedLogBean(String resourceName, LocalDateTime slotStart, LocalDateTime loggedAt, String reason) {
}
