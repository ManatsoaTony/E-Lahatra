package mg.elahatra.config;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import mg.elahatra.dto.SignalementForm;
import mg.elahatra.entity.Agent;
import mg.elahatra.entity.FileAttente;
import mg.elahatra.entity.Ligne;
import mg.elahatra.enums.EtatFile;
import mg.elahatra.repository.AgentRepository;
import mg.elahatra.repository.FileAttenteRepository;
import mg.elahatra.repository.LigneRepository;
import mg.elahatra.repository.SignalementRepository;
import mg.elahatra.service.SignalementService;

/**
 * Données de démonstration.
 * Les lignes 127, 128 et 184 correspondent aux arrêts de Tsimbazaza où les entretiens de l'étape 1 ont été réalisés.
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDonnees(LigneRepository ligneRepository,
                                  FileAttenteRepository fileRepository,
                                  AgentRepository agentRepository,
                                  SignalementRepository signalementRepository,
                                  SignalementService signalementService,
                                  PasswordEncoder passwordEncoder,
                                  @Value("${elahatra.agent.identifiant}") String agentId,
                                  @Value("${elahatra.agent.mot-de-passe}") String agentMotDePasse) {
        return args -> {
            initialiserAgent(agentRepository, passwordEncoder, agentId, agentMotDePasse);
            initialiserLignes(ligneRepository, fileRepository, signalementRepository, signalementService);
        };
    }

    /** Crée le compte agent ; un mot de passe encore en clair (ancienne version) est remplacé par son empreinte. */
    void initialiserAgent(AgentRepository repo, PasswordEncoder encoder, String id, String motDePasse) {
        Agent agent = repo.findByIdentifiant(id).orElseGet(() -> new Agent("Agent Rakoto", id, ""));
        if (agent.getMotDePasse() == null || !agent.getMotDePasse().startsWith("$2")) {
            agent.setMotDePasse(encoder.encode(motDePasse));
            repo.save(agent);
        }
    }

    private void initialiserLignes(LigneRepository ligneRepository, FileAttenteRepository fileRepository,
                                   SignalementRepository signalementRepository,
                                   SignalementService signalementService) {
        // Base déjà au format actuel : on ne touche à rien.
        if (ligneRepository.findByNumero("127").isPresent()) {
            return;
        }
        // Ancienne démo (lignes 101 à 104) : remise à zéro.
        signalementRepository.deleteAllInBatch();
        fileRepository.deleteAllInBatch();
        ligneRepository.deleteAllInBatch();

        Ligne l127 = ligneRepository.save(new Ligne("127", "Zone A - côté gauche de l'arrêt",
                "Marquage au sol « 127 » et panneau à l'entrée de la zone."));
        Ligne l128 = ligneRepository.save(new Ligne("128", "Zone B - au milieu de l'arrêt",
                "Marquage au sol « 128 » et panneau à l'entrée de la zone."));
        Ligne l184 = ligneRepository.save(new Ligne("184", "Zone C - côté droit de l'arrêt",
                "Marquage au sol « 184 » et panneau à l'entrée de la zone."));

        fileRepository.save(new FileAttente(l127));
        FileAttente f128 = new FileAttente(l128);
        f128.setEtat(EtatFile.EMBARQUEMENT_EN_COURS);
        fileRepository.save(f128);
        fileRepository.save(new FileAttente(l184));

        SignalementForm a = new SignalementForm();
        a.setIdentifiant("Hery");
        signalementService.signaler(l127.getId(), a, UUID.randomUUID().toString());

        SignalementForm b = new SignalementForm();
        b.setIdentifiant("Voahangy");
        b.setBesoinAssistance(true);
        signalementService.signaler(l127.getId(), b, UUID.randomUUID().toString());
    }
}
