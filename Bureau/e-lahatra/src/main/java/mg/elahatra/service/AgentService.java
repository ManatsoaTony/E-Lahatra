package mg.elahatra.service;

import java.util.Optional;

import mg.elahatra.entity.Agent;

public interface AgentService {
    Optional<Agent> authentifier(String identifiant, String motDePasse);
}
