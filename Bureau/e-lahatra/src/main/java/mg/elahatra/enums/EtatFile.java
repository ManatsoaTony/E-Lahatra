package mg.elahatra.enums;

public enum EtatFile {
    EN_ATTENTE("En attente", "attente",
            "La file se constitue. Placez-vous dans la zone de votre ligne."),
    EMBARQUEMENT_EN_COURS("Embarquement en cours", "cours",
            "Les passagers montent dans le bus, dans l'ordre de la file."),
    EMBARQUEMENT_TERMINE("Embarquement terminé", "termine",
            "L'embarquement est clos. Attendez la prochaine rotation.");

    private final String libelle;
    private final String css;
    private final String description;

    EtatFile(String libelle, String css, String description) {
        this.libelle = libelle;
        this.css = css;
        this.description = description;
    }

    public String getLibelle() { return libelle; }
    public String getCss() { return css; }
    public String getDescription() { return description; }
}
