package mg.elahatra.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ligne")
public class Ligne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Column(nullable = false)
    private String zoneAttente;

    @Column(length = 500)
    private String description;

    public Ligne() {}

    public Ligne(String numero, String zoneAttente, String description) {
        this.numero = numero;
        this.zoneAttente = zoneAttente;
        this.description = description;
    }

    /** Couleur d'affichage stable (0 à 3), déduite du numéro ; le numéro reste toujours lisible. */
    public int getCouleurCss() { return Math.floorMod(numero == null ? 0 : numero.hashCode(), 4); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getZoneAttente() { return zoneAttente; }
    public void setZoneAttente(String zoneAttente) { this.zoneAttente = zoneAttente; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
