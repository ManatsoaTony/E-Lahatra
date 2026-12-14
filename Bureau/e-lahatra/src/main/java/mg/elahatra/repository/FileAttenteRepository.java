package mg.elahatra.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import mg.elahatra.entity.FileAttente;

public interface FileAttenteRepository extends JpaRepository<FileAttente, Long> {
    Optional<FileAttente> findByLigneId(Long ligneId);
}
