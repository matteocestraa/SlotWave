package it.uniroma2.ispw.slotwave.model;

public enum PolicyType {
    FIFO("FIFO", "Il posto liberato va a chi e' in lista da piu' tempo."),
    PRIORITY_SCORE("Priority score", "Il posto va all'utente con punteggio di priorita' piu' alto (parita': ordine di ingresso)."),
    NEAREST_SLOT("Nearest slot", "Il posto va prima a chi attende lo slot piu' vicino nel tempo, sulla stessa risorsa.");

    private final String label;
    private final String description;

    PolicyType(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }
}
