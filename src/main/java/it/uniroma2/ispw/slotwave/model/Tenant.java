package it.uniroma2.ispw.slotwave.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class Tenant implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String name;

    public Tenant(String id, String name) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
