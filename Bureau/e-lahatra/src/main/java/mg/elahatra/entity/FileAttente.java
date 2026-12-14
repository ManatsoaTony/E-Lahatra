package mg.elahatra.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import mg.elahatra.enums.EtatFile;

@Entity
@Table(name = "file_attente")
public class FileAttente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "ligne_id", unique = true)
    private Ligne ligne;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EtatFile etat = EtatFile.EN_ATTENTE;

    private LocalDateTime dateMiseAJour = LocalDateTime.now();

    public FileAttente() {}

    public FileAttente(Ligne ligne) { this.ligne = ligne; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Ligne getLigne() { return ligne; }
    public void setLigne(Ligne ligne) { this.ligne = ligne; }
    public EtatFile getEtat() { return etat; }
    public void setEtat(EtatFile etat) { this.etat = etat; }
    public LocalDateTime getDateMiseAJour() { return dateMiseAJour; }
    public void setDateMiseAJour(LocalDateTime dateMiseAJour) { this.dateMiseAJour = dateMiseAJour; }
}
