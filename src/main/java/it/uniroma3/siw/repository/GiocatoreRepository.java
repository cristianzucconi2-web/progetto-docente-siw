package it.uniroma3.siw.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import it.uniroma3.siw.model.Giocatore;
import it.uniroma3.siw.model.Torneo;

public interface GiocatoreRepository extends JpaRepository<Giocatore, Long> {
    // Il metodo findAll() è già incluso!
    boolean existsByNome(String nome);

}
	