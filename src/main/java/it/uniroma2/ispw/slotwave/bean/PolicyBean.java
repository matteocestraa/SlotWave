package it.uniroma2.ispw.slotwave.bean;

import it.uniroma2.ispw.slotwave.exception.InvalidInputException;
import it.uniroma2.ispw.slotwave.model.PolicyType;

public class PolicyBean {
    public static final int MAX_WINDOW_MINUTES = 24 * 60;

    private String resourceId;
    private PolicyType policyType;
    private int confirmationWindowMinutes;

    public void setResourceId(String resourceId) throws InvalidInputException {
        if (resourceId == null || resourceId.isBlank()) {
            throw new InvalidInputException("Scegli una risorsa");
        }
        this.resourceId = resourceId;
    }

    public void setPolicyType(PolicyType policyType) throws InvalidInputException {
        if (policyType == null) {
            throw new InvalidInputException("Scegli un criterio di assegnazione");
        }
        this.policyType = policyType;
    }

    public void setConfirmationWindowMinutes(int minutes) throws InvalidInputException {
        if (minutes <= 0 || minutes > MAX_WINDOW_MINUTES) {
            throw new InvalidInputException("La finestra di conferma deve essere tra 1 e " + MAX_WINDOW_MINUTES + " minutes");
        }
        this.confirmationWindowMinutes = minutes;
    }

    public String getResourceId() {
        return resourceId;
    }

    public PolicyType getPolicyType() {
        return policyType;
    }

    public int getConfirmationWindowMinutes() {
        return confirmationWindowMinutes;
    }
}
