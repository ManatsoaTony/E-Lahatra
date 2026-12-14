package mg.elahatra.service;

import java.util.List;
import java.util.Optional;

import mg.elahatra.dto.SignalementForm;
import mg.elahatra.entity.Signalement;

public interface SignalementService {
    Signalement signaler(Long ligneId, SignalementForm form, String jeton);
    Optional<Signalement> mien(Long ligneId, String jeton);
    void annuler(Long ligneId, String jeton);
    Signalement confirmer(Long signalementId);
    /** Retire un signalement de la liste et renvoie l'identifiant de la ligne concernée. */
    Long retirer(Long signalementId);
    void vider(Long ligneId);
    List<Signalement> parLigne(Long ligneId);
}
