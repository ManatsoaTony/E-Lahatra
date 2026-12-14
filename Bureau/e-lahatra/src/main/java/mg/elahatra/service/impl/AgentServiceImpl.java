package mg.elahatra.service.impl;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import mg.elahatra.entity.Agent;
import mg.elahatra.repository.AgentRepository;
import mg.elahatra.service.AgentService;

@Service
public class AgentServiceImpl implements AgentService {

    private final AgentRepository agentRepository;
    private final PasswordEncoder passwordEncoder;

    public AgentServiceImpl(AgentRepository agentRepository, PasswordEncoder passwordEncoder) {
        this.agentRepository = agentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Optional<Agent> authentifier(String identifiant, String motDePasse) {
        return agentRepository.findByIdentifiant(identifiant)
                .filter(a -> passwordEncoder.matches(motDePasse, a.getMotDePasse()));
    }
}
