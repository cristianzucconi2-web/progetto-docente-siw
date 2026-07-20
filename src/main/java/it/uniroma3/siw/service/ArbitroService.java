package it.uniroma3.siw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import it.uniroma3.siw.model.Arbitro;
import it.uniroma3.siw.repository.ArbitroRepository;

import java.util.List;

@Service
public class ArbitroService {
    @Autowired
    private ArbitroRepository arbitroRepository;

    @Transactional
    public Arbitro save(Arbitro arbitro) {
        return arbitroRepository.save(arbitro);
    }

    @Transactional(readOnly = true)
    public List<Arbitro> findAll() {
        return arbitroRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Arbitro> findAll(Pageable pageable) {
        return arbitroRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public long count() {
        return arbitroRepository.count();
    }

    @Transactional(readOnly = true)
    public Arbitro findById(Long id) {
        return arbitroRepository.findById(id).orElse(null);
    }

    @Transactional
    public void deleteById(Long id) {
        arbitroRepository.deleteById(id);
    }
}
