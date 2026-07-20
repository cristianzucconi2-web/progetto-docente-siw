package it.uniroma3.siw.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import it.uniroma3.siw.model.Squadra;
import it.uniroma3.siw.repository.SquadraRepository;

@Service
public class SquadraService {

    @Autowired
    private SquadraRepository squadraRepository;

    @Transactional
    public void save(Squadra squadra) {
        squadraRepository.save(squadra);
    }
    
    @Transactional(readOnly = true)
    public Long count() {
        return squadraRepository.count();
    }
    
    @Transactional(readOnly = true)
    public Squadra findById(Long id) {
        return squadraRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Squadra> findAll() {
        return squadraRepository.findAll();
    }

    @Transactional
    public void deleteById(Long id) {
        squadraRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public boolean existsByNome(String nome) {
        return squadraRepository.existsByNome(nome);
    }
}