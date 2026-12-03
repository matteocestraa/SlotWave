package it.uniroma2.ispw.slotwave.bean;

import java.time.LocalDateTime;

public record BookingBean(String id, String slotId, String resourceName, LocalDateTime start, LocalDateTime end, String state) {
}
