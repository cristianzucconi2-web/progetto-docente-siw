package it.uniroma3.siw.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import it.uniroma3.siw.model.Partita;
import it.uniroma3.siw.repository.PartitaRepository;
import it.uniroma3.siw.repository.SquadraRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class PartitaService {

    @Autowired
    private PartitaRepository partitaRepository;
    @Autowired private SquadraService squadraService;


    @Transactional
    public void save(Partita partita) {
        // Recuperiamo le entità reali dal DB usando gli ID presi dal form
        if (partita.getTeamHome() != null && partita.getTeamHome().getId() != null) {
            partita.setTeamHome(squadraService.findById(partita.getTeamHome().getId()));
        }
        if (partita.getTeamAway() != null && partita.getTeamAway().getId() != null) {
            partita.setTeamAway(squadraService.findById(partita.getTeamAway().getId()));
        }
        
        partitaRepository.save(partita);
    }

    @Transactional(readOnly = true)
    public List<Partita> findByTorneo(Long torneoId) {
        // Qui useremo la versione "ottimizzata"
        return partitaRepository.findByTorneoIdWithTeams(torneoId);
    }
    @Transactional(readOnly = true)
    public Partita findById(Long id) {
        // Ora usiamo la query ottimizzata che abbiamo appena creato nel repository
    	System.out.println("--- STO CHIAMANDO LA QUERY OTTIMIZZATA PER ID: " + id + " ---");
        return partitaRepository.findByIdWithTeams(id).orElse(null);
    }
    @Transactional
    public void deleteById(Long id) {
        partitaRepository.deleteById(id);
    }
    
    @Transactional
    public void delete(Partita partita) { 
        partitaRepository.delete(partita);
    }
    
    @Transactional(readOnly = true)
    public List<Partita> findAll() {
        return partitaRepository.findAll();
    }
    
    public void deleteAll(List<Partita> partita) { 
        partitaRepository.deleteAll(partita);
    }
    
    public void saveAll(List<Partita> partita) { 
        partitaRepository.saveAll(partita);
    }
    
}