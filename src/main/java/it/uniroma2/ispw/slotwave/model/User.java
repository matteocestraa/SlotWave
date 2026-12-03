package it.uniroma2.ispw.slotwave.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class User implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String email;
    private final String fullName;
    private final String passwordHash;
    private final Role role;
    private final String tenantId;
    private final int priorityScore;

    public User(String id, String email, String fullName, String passwordHash, Role role, String tenantId, int priorityScore) {
        this.id = Objects.requireNonNull(id);
        this.email = Objects.requireNonNull(email);
        this.fullName = Objects.requireNonNull(fullName);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.role = Objects.requireNonNull(role);
        this.tenantId = tenantId;
        this.priorityScore = priorityScore;
    }

    public String getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public String getTenantId() {
        return tenantId;
    }

    public int getPriorityScore() {
        return priorityScore;
    }

    public User withPasswordHash(String newPasswordHash) {
        return new User(id, email, fullName, newPasswordHash, role, tenantId, priorityScore);
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
