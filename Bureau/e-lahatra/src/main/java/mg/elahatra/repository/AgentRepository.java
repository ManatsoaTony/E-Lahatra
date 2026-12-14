package mg.elahatra.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import mg.elahatra.entity.Agent;

public interface AgentRepository extends JpaRepository<Agent, Long> {
    Optional<Agent> findByIdentifiant(String identifiant);
}
