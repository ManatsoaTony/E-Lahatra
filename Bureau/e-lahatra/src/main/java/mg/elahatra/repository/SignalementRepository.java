package mg.elahatra.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import mg.elahatra.entity.Signalement;
import mg.elahatra.enums.EtatFile;
import mg.elahatra.enums.StatutValidation;

public interface SignalementRepository extends JpaRepository<Signalement, Long> {

    List<Signalement> findByLigneIdOrderByDateSignalementAsc(Long ligneId);

    long countByLigneIdAndStatut(Long ligneId, StatutValidation statut);

    long countByLigneIdAndBesoinAssistanceTrue(Long ligneId);

    /** Doublon de nom sur une même ligne (insensible à la casse). */
    boolean existsByLigneIdAndIdentifiantTemporaireIgnoreCase(Long ligneId, String identifiantTemporaire);

    Optional<Signalement> findFirstByLigneIdAndJeton(Long ligneId, String jeton);

    boolean existsByLigneIdAndCode(Long ligneId, String code);

    /** Signalements encore actifs d'un appareil : ceux dont la file n'est pas terminée. */
    @Query("select s from Signalement s where s.jeton = :jeton and not exists "
         + "(select f.id from FileAttente f where f.ligne = s.ligne and f.etat = :termine)")
    List<Signalement> actifsParJeton(@Param("jeton") String jeton, @Param("termine") EtatFile termine);

    @Modifying
    @Query("delete from Signalement s where s.ligne.id = :ligneId")
    void supprimerParLigne(@Param("ligneId") Long ligneId);
}
