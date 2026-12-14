package mg.elahatra.service.impl;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mg.elahatra.entity.FileAttente;
import mg.elahatra.enums.EtatFile;
import mg.elahatra.exception.RessourceIntrouvableException;
import mg.elahatra.repository.FileAttenteRepository;
import mg.elahatra.service.FileAttenteService;

@Service
public class FileAttenteServiceImpl implements FileAttenteService {

    private final FileAttenteRepository fileRepository;

    public FileAttenteServiceImpl(FileAttenteRepository fileRepository) {
        this.fileRepository = fileRepository;
    }

    @Override
    @Transactional
    public void changerEtat(Long ligneId, EtatFile etat) {
        FileAttente f = fileRepository.findByLigneId(ligneId)
                .orElseThrow(() -> new RessourceIntrouvableException("File introuvable pour cette ligne."));
        f.setEtat(etat);
        f.setDateMiseAJour(LocalDateTime.now());
        fileRepository.save(f);
    }
}
