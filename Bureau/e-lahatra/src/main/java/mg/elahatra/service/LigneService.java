package mg.elahatra.service;

import java.util.List;

import mg.elahatra.dto.LigneVue;
import mg.elahatra.entity.Ligne;

public interface LigneService {
    Ligne parId(Long id);
    List<LigneVue> vues();
    LigneVue vue(Long id);
}
