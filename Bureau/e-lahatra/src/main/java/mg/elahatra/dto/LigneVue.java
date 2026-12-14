package mg.elahatra.dto;

import java.time.LocalDateTime;

import mg.elahatra.entity.Ligne;
import mg.elahatra.enums.EtatFile;

/** Vue d'une ligne : infos + état de la file + compteurs pour l'agent. */
public class LigneVue {

    private final Ligne ligne;
    private final EtatFile etat;
    private final LocalDateTime dateMiseAJour;
    private final long nbAValider;
    private final long nbAssistance;

    public LigneVue(Ligne ligne, EtatFile etat, LocalDateTime dateMiseAJour, long nbAValider, long nbAssistance) {
        this.ligne = ligne;
        this.etat = etat;
        this.dateMiseAJour = dateMiseAJour;
        this.nbAValider = nbAValider;
        this.nbAssistance = nbAssistance;
    }

    public Ligne getLigne() { return ligne; }
    public EtatFile getEtat() { return etat; }
    public LocalDateTime getDateMiseAJour() { return dateMiseAJour; }
    public long getNbAValider() { return nbAValider; }
    public long getNbAssistance() { return nbAssistance; }
    public boolean isTermine() { return etat == EtatFile.EMBARQUEMENT_TERMINE; }
    public boolean isEnCours() { return etat == EtatFile.EMBARQUEMENT_EN_COURS; }
}
