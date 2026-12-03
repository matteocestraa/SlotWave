package it.uniroma2.ispw.slotwave.bean;

public record UserBean(String id, String email, String fullName, boolean admin, String tenantId) {
}
