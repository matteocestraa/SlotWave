package it.uniroma2.ispw.slotwave.bean;

import it.uniroma2.ispw.slotwave.exception.InvalidInputException;

public class TenantRegistrationBean extends RegistrationBean {
    private static final int ORG_MIN = 2;
    private static final int ORG_MAX = 100;

    private String organizationName;

    public void setOrganizationName(String name) throws InvalidInputException {
        String value = name == null ? "" : name.trim().replaceAll("\\s+", " ");
        if (value.length() < ORG_MIN || value.length() > ORG_MAX) {
            throw new InvalidInputException("Il nome della struttura deve avere tra " + ORG_MIN + " e " + ORG_MAX + " caratteri");
        }
        this.organizationName = value;
    }

    public String getOrganizationName() {
        return organizationName;
    }
}
