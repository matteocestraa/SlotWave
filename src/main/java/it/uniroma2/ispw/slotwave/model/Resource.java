package it.uniroma2.ispw.slotwave.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class Resource implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    public static final int DEFAULT_CONFIRMATION_MINUTES = 30;

    private final String id;
    private final String tenantId;
    private final String name;
    private final String type;
    private PolicyType policyType;
    private int confirmationWindowMinutes;

    public Resource(String id, String tenantId, String name, String type, PolicyType policyType, int confirmationWindowMinutes) {
        this.id = Objects.requireNonNull(id);
        this.tenantId = Objects.requireNonNull(tenantId);
        this.name = Objects.requireNonNull(name);
        this.type = Objects.requireNonNull(type);
        configurePolicy(policyType, confirmationWindowMinutes);
    }

    public final void configurePolicy(PolicyType newPolicy, int windowMinutes) {
        if (windowMinutes <= 0) {
            throw new IllegalArgumentException("The confirmation window must be positive");
        }
        this.policyType = Objects.requireNonNull(newPolicy);
        this.confirmationWindowMinutes = windowMinutes;
    }

    public String getId() {
        return id;
    }

    public String getTenantId() {
        return tenantId;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public PolicyType getPolicyType() {
        return policyType;
    }

    public int getConfirmationWindowMinutes() {
        return confirmationWindowMinutes;
    }
}
