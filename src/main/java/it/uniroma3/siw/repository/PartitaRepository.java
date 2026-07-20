package it.uniroma3.siw.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import it.uniroma3.siw.model.Partita;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PartitaRepository extends JpaRepository<Partita, Long>, JpaSpecificationExecutor<Partita> {
    long countByDataOraBetween(LocalDateTime start, LocalDateTime end);

    public List<Partita> findByTorneoId(Long torneoId);   // senza guardare già dentro le squadre
    
    //per vedere le partite di una torneo
    @Query("SELECT p FROM Partita p JOIN FETCH p.teamHome JOIN FETCH p.teamAway WHERE p.torneo.id = :torneoId")
    List<Partita> findByTorneoIdWithTeams(@Param("torneoId") Long torneoId);
    
 // per vedere le partite di una squadra
    @Query("SELECT p FROM Partita p JOIN FETCH p.teamHome JOIN FETCH p.teamAway WHERE p.teamHome.id = :squadraId OR p.teamAway.id = :squadraId")
    List<Partita> findBySquadraIdWithTeams(@Param("squadraId") Long squadraId);
    
    @Query("SELECT p FROM Partita p LEFT JOIN FETCH p.teamHome LEFT JOIN FETCH p.teamAway WHERE p.id = :id")
    Optional<Partita> findByIdWithTeams(@Param("id") Long id);
    
}

