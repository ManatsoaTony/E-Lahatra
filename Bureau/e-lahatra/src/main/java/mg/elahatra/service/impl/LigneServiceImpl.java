package mg.elahatra.service.impl;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import mg.elahatra.dto.LigneVue;
import mg.elahatra.entity.FileAttente;
import mg.elahatra.entity.Ligne;
import mg.elahatra.enums.EtatFile;
import mg.elahatra.enums.StatutValidation;
import mg.elahatra.exception.RessourceIntrouvableException;
import mg.elahatra.repository.FileAttenteRepository;
import mg.elahatra.repository.LigneRepository;
import mg.elahatra.repository.SignalementRepository;
import mg.elahatra.service.LigneService;

@Service
public class LigneServiceImpl implements LigneService {

    private final LigneRepository ligneRepository;
    private final FileAttenteRepository fileRepository;
    private final SignalementRepository signalementRepository;

    public LigneServiceImpl(LigneRepository ligneRepository,
                            FileAttenteRepository fileRepository,
                            SignalementRepository signalementRepository) {
        this.ligneRepository = ligneRepository;
        this.fileRepository = fileRepository;
        this.signalementRepository = signalementRepository;
    }

    @Override
    public Ligne parId(Long id) {
        return ligneRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("La ligne demandée n'existe pas."));
    }

    @Override
    public List<LigneVue> vues() {
        return ligneRepository.findAll(Sort.by("numero")).stream().map(this::construire).toList();
    }

    @Override
    public LigneVue vue(Long id) {
        return construire(parId(id));
    }

    private LigneVue construire(Ligne l) {
        FileAttente f = fileRepository.findByLigneId(l.getId()).orElse(null);
        EtatFile etat = (f != null) ? f.getEtat() : EtatFile.EN_ATTENTE;
        return new LigneVue(
                l,
                etat,
                f != null ? f.getDateMiseAJour() : null,
                signalementRepository.countByLigneIdAndStatut(l.getId(), StatutValidation.NON_CONFIRME),
                signalementRepository.countByLigneIdAndBesoinAssistanceTrue(l.getId()));
    }
}
