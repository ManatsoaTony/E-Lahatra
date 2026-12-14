package mg.elahatra.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import mg.elahatra.enums.StatutValidation;

@Entity
@Table(name = "signalement")
public class Signalement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ligne_id")
    private Ligne ligne;

    @Column(nullable = false, length = 50)
    private String identifiantTemporaire;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutValidation statut = StatutValidation.NON_CONFIRME;

    /** Jeton anonyme du navigateur : empêche un même appareil de signaler plusieurs fois. */
    @Column(length = 64)
    private String jeton;

    /** Code court présenté à l'agent pour vérifier que la personne présente est bien l'auteur du signalement. */
    @Column(length = 8)
    private String code;

    private boolean besoinAssistance;

    private LocalDateTime dateSignalement = LocalDateTime.now();

    public boolean isConfirme() { return statut == StatutValidation.CONFIRME; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Ligne getLigne() { return ligne; }
    public void setLigne(Ligne ligne) { this.ligne = ligne; }
    public String getIdentifiantTemporaire() { return identifiantTemporaire; }
    public void setIdentifiantTemporaire(String identifiantTemporaire) { this.identifiantTemporaire = identifiantTemporaire; }
    public StatutValidation getStatut() { return statut; }
    public void setStatut(StatutValidation statut) { this.statut = statut; }
    public String getJeton() { return jeton; }
    public void setJeton(String jeton) { this.jeton = jeton; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public boolean isBesoinAssistance() { return besoinAssistance; }
    public void setBesoinAssistance(boolean besoinAssistance) { this.besoinAssistance = besoinAssistance; }
    public LocalDateTime getDateSignalement() { return dateSignalement; }
    public void setDateSignalement(LocalDateTime dateSignalement) { this.dateSignalement = dateSignalement; }
}
