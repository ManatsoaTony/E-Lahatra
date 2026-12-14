package mg.elahatra.enums;

public enum StatutValidation {
    NON_CONFIRME("À valider par l'agent"),
    CONFIRME("Présence confirmée");

    private final String libelle;

    StatutValidation(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }
}
