package it.uniroma2.ispw.slotwave.bean;

import java.time.LocalDateTime;

public record NotificationBean(String message, LocalDateTime createdAt, boolean read) {
}
