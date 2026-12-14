package mg.elahatra.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import mg.elahatra.entity.Ligne;

public interface LigneRepository extends JpaRepository<Ligne, Long> {
    Optional<Ligne> findByNumero(String numero);
}
