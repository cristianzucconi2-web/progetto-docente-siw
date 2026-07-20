package it.uniroma3.siw.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import it.uniroma3.siw.model.Torneo;
import java.util.Optional;

public interface TorneoRepository extends JpaRepository<Torneo, Long>, JpaSpecificationExecutor<Torneo> {

    // Strategia C: JOIN FETCH JPQL
    @Query("SELECT DISTINCT t FROM Torneo t " +
           "LEFT JOIN FETCH t.partite p " +
           "WHERE t.id = :id")
    Optional<Torneo> findByIdWithDetails(@Param("id") Long id);

    // Strategia D: EntityGraph dichiarativo (type FETCH di default -> genera 1 query con JOIN)
    @EntityGraph(attributePaths = {"partite"})
    Optional<Torneo> findWithEntityGraphById(Long id);

    // Strategia B: EAGER reale. Type LOAD forza il caricamento immediato di "partite"
    // con una query aggiuntiva (comportamento equivalente a fetch = FetchType.EAGER
    // sul mapping), invece di un singolo JOIN come nella strategia FETCH/JOIN FETCH.
    @EntityGraph(attributePaths = {"partite"}, type = EntityGraph.EntityGraphType.LOAD)
    Optional<Torneo> findWithEagerLoadById(Long id);
}