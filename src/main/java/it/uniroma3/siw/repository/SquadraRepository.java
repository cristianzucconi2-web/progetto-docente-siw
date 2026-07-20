package it.uniroma3.siw.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import it.uniroma3.siw.model.Squadra;
import java.util.Optional;

public interface SquadraRepository extends JpaRepository<Squadra, Long>, JpaSpecificationExecutor<Squadra> {
    // Utile per controllare se esiste già una squadra con quel nome prima di salvarla
    boolean existsByNome(String nome);
    
    // Utile per trovare una squadra specifica per nome
    Optional<Squadra> findByNome(String nome);
}