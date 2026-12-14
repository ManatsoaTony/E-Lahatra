package mg.elahatra.service.impl;

import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mg.elahatra.dto.SignalementForm;
import mg.elahatra.entity.Ligne;
import mg.elahatra.entity.Signalement;
import mg.elahatra.enums.EtatFile;
import mg.elahatra.enums.StatutValidation;
import mg.elahatra.exception.OperationInvalideException;
import mg.elahatra.exception.RessourceIntrouvableException;
import mg.elahatra.repository.FileAttenteRepository;
import mg.elahatra.repository.LigneRepository;
import mg.elahatra.repository.SignalementRepository;
import mg.elahatra.service.SignalementService;

@Service
public class SignalementServiceImpl implements SignalementService {

    private static final SecureRandom ALEA = new SecureRandom();

    private final SignalementRepository signalementRepository;
    private final LigneRepository ligneRepository;
    private final FileAttenteRepository fileRepository;

    public SignalementServiceImpl(SignalementRepository signalementRepository,
                                  LigneRepository ligneRepository,
                                  FileAttenteRepository fileRepository) {
        this.signalementRepository = signalementRepository;
        this.ligneRepository = ligneRepository;
        this.fileRepository = fileRepository;
    }

    @Override
    @Transactional
    public Signalement signaler(Long ligneId, SignalementForm form, String jeton) {
        Ligne ligne = ligneRepository.findById(ligneId)
                .orElseThrow(() -> new RessourceIntrouvableException("La ligne demandée n'existe pas."));

        boolean termine = fileRepository.findByLigneId(ligneId)
                .map(f -> f.getEtat() == EtatFile.EMBARQUEMENT_TERMINE)
                .orElse(false);
        if (termine) {
            throw new OperationInvalideException(
                    "L'embarquement de cette ligne est terminé : le signalement n'est plus possible.");
        }

        // Règle 1 : un appareil ne peut avoir qu'un seul signalement actif, toutes lignes confondues.
        List<Signalement> actifs = signalementRepository.actifsParJeton(jeton, EtatFile.EMBARQUEMENT_TERMINE);
        if (!actifs.isEmpty()) {
            Signalement existant = actifs.get(0);
            String meme = existant.getLigne().getId().equals(ligneId)
                    ? "Vous avez déjà signalé votre présence sur cette ligne."
                    : "Vous avez déjà signalé votre présence sur la ligne " + existant.getLigne().getNumero()
                      + ". Annulez ce signalement avant d'en faire un autre.";
            throw new OperationInvalideException(meme);
        }

        // Règle 2 : un même nom ne peut apparaître qu'une fois dans la file d'une ligne.
        String identifiant = form.getIdentifiant().trim().replaceAll("\\s+", " ");
        if (signalementRepository.existsByLigneIdAndIdentifiantTemporaireIgnoreCase(ligneId, identifiant)) {
            throw new OperationInvalideException(
                    "« " + identifiant + " » est déjà utilisé dans cette file. "
                    + "Ajoutez une initiale ou un chiffre pour vous distinguer (ex. : " + identifiant + " 2).");
        }

        Signalement s = new Signalement();
        s.setLigne(ligne);
        s.setIdentifiantTemporaire(identifiant);
        s.setBesoinAssistance(form.isBesoinAssistance());
        s.setJeton(jeton);
        s.setCode(genererCode(ligneId));
        return signalementRepository.save(s);
    }

    @Override
    public Optional<Signalement> mien(Long ligneId, String jeton) {
        if (jeton == null || jeton.isBlank()) {
            return Optional.empty();
        }
        return signalementRepository.findFirstByLigneIdAndJeton(ligneId, jeton);
    }

    @Override
    @Transactional
    public void annuler(Long ligneId, String jeton) {
        Signalement s = mien(ligneId, jeton)
                .orElseThrow(() -> new OperationInvalideException("Aucun signalement à annuler sur cette ligne."));
        signalementRepository.delete(s);
    }

    @Override
    @Transactional
    public Signalement confirmer(Long signalementId) {
        Signalement s = signalementRepository.findById(signalementId)
                .orElseThrow(() -> new RessourceIntrouvableException("Signalement introuvable."));
        s.setStatut(StatutValidation.CONFIRME);
        return signalementRepository.save(s);
    }

    @Override
    @Transactional
    public Long retirer(Long signalementId) {
        Signalement s = signalementRepository.findById(signalementId)
                .orElseThrow(() -> new RessourceIntrouvableException("Signalement introuvable."));
        Long ligneId = s.getLigne().getId();
        signalementRepository.delete(s);
        return ligneId;
    }

    @Override
    @Transactional
    public void vider(Long ligneId) {
        signalementRepository.supprimerParLigne(ligneId);
    }

    @Override
    public List<Signalement> parLigne(Long ligneId) {
        return signalementRepository.findByLigneIdOrderByDateSignalementAsc(ligneId);
    }

    /** Code à 4 chiffres, unique dans la file d'une ligne. */
    private String genererCode(Long ligneId) {
        for (int i = 0; i < 50; i++) {
            String code = String.format("%04d", ALEA.nextInt(10_000));
            if (!signalementRepository.existsByLigneIdAndCode(ligneId, code)) {
                return code;
            }
        }
        throw new OperationInvalideException("Impossible de générer un code, veuillez réessayer.");
    }
}
