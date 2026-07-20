package it.uniroma3.siw.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.uniroma3.siw.model.Arbitro;
import it.uniroma3.siw.model.Commento;
import it.uniroma3.siw.repository.ArbitroRepository;
import it.uniroma3.siw.repository.CommentoRepository;

@Service
public class CommentoService {
    @Autowired
	private CommentoRepository commentoRepository;

    @Transactional(readOnly = true)
    public List<Commento> findByPartitaId(Long partitaId) {
        return commentoRepository.findByPartitaId(partitaId);
    }
    @Transactional
    public Commento save(Commento commento) {
        return commentoRepository.save(commento);
    }

    @Transactional(readOnly = true)
    public List<Commento> findAll() {
        return commentoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Commento> findAll(Pageable pageable) {
        return commentoRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public long count() {
        return commentoRepository.count();
    }

    @Transactional(readOnly = true)
    public Commento findById(Long id) {
        return commentoRepository.findById(id).orElse(null);
    }

    @Transactional
    public void deleteById(Long id) {
        commentoRepository.deleteById(id);
    }

}
