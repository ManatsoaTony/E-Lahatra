package mg.elahatra.service;

import mg.elahatra.enums.EtatFile;

public interface FileAttenteService {
    void changerEtat(Long ligneId, EtatFile etat);
}
