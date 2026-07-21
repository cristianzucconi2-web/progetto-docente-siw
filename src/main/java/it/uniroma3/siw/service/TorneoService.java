package it.uniroma3.siw.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.uniroma3.siw.model.Arbitro;
import it.uniroma3.siw.model.ClassificaRiga;
import it.uniroma3.siw.model.Partita;
import it.uniroma3.siw.model.Partita.StatoPartita;
import it.uniroma3.siw.model.Squadra;
import it.uniroma3.siw.model.Torneo;
import it.uniroma3.siw.repository.PartitaRepository;
import it.uniroma3.siw.repository.TorneoRepository;

@Service
public class TorneoService {

    @Autowired
    private TorneoRepository torneoRepository;
    @Autowired private PartitaService partitaService;
    @Autowired private ArbitroService arbitroService;
    @Autowired private SquadraService squadraService;
    @Autowired private PartitaRepository partitaRepository;

    @Transactional
    public void save(Torneo torneo) {
        torneoRepository.save(torneo);
    }

    @Transactional(readOnly = true)
    public Long count() {
        return torneoRepository.count();
    }
    
    @Transactional(readOnly = true)
    public Torneo findById(Long id) {
        return torneoRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public Torneo findByIdEagerLoad(Long id) {
        return torneoRepository.findWithEagerLoadById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public Torneo findByIdOptimized(Long id) {
        return torneoRepository.findByIdWithDetails(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public Torneo findByIdEntityGraph(Long id) {
        return torneoRepository.findWithEntityGraphById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Torneo> findAll() {
        return torneoRepository.findAll();
    }

    @Transactional
    public void deleteById(Long id) {
        torneoRepository.deleteById(id);
    }
    
    
    @Transactional (readOnly=true)
    public List<Squadra> trovaSquadreTorneo(Long id) {
        Torneo t = this.findById(id);
        return t != null && t.getSquadre() != null ? new ArrayList<>(t.getSquadre()) : new ArrayList<>();
    }
    
    @Transactional
    public void generaCalendario(Long torneoId) {
        Torneo torneo = torneoRepository.findById(torneoId).orElse(null);
        if (torneo == null || torneo.getSquadre().size() < 2) return;

        // 1. Cancella partite esistenti per questo torneo
        List<Partita> esistenti = partitaService.findByTorneo(torneoId);
        partitaService.deleteAll(esistenti);

        List<Squadra> squadre = new ArrayList<>(torneo.getSquadre());
        int n = squadre.size();
        
        // Gestione numero dispari: aggiungiamo una squadra "ghost" (null) che riposa
        boolean dispari = (n % 2 != 0);
        if (dispari) squadre.add(null);
        int numPartecipanti = squadre.size();
        
        List<Arbitro> arbitri = arbitroService.findAll();
        int giornate = numPartecipanti - 1;
        int partitePerGiornata = numPartecipanti / 2;
        LocalDateTime startDate = LocalDateTime.of(torneo.getAnno(), 9, 12, 15, 0);

        List<Partita> tutteLePartite = new ArrayList<>();

        // 2. Algoritmo Round Robin
        for (int round = 0; round < giornate; round++) {
            for (int i = 0; i < partitePerGiornata; i++) {
                int homeIdx = (round + i) % (numPartecipanti - 1);
                int awayIdx = (numPartecipanti - 1 - i + round) % (numPartecipanti - 1);
                if (i == 0) awayIdx = numPartecipanti - 1;

                Squadra home = squadre.get(homeIdx);
                Squadra away = squadre.get(awayIdx);

                if (home != null && away != null) {
                    Partita p = new Partita();
                    p.setTorneo(torneo);
                    p.setTeamHome(home);
                    p.setTeamAway(away);
                    p.setDataOra(startDate.plusWeeks(round).plusHours(i * 2));
                    p.setLuogo("Campo " + home.getNome());
                    p.setStato(Partita.StatoPartita.SCHEDULED);
                    if (!arbitri.isEmpty()) p.setArbitro(arbitri.get((round + i) % arbitri.size()));
                    tutteLePartite.add(p);
                }
            }
        }
        partitaService.saveAll(tutteLePartite);
    }
    
    
    @Transactional(readOnly = true)
    public List<ClassificaRiga> calcolaClassifica(Long torneoId) {
        Torneo torneo = torneoRepository.findById(torneoId).get();
        Map<Long, ClassificaRiga> mappaClassifica = new HashMap<>();

        // Inizializza la mappa con le squadre attualmente partecipanti
        for (Squadra s : torneo.getSquadre()) {
            mappaClassifica.put(s.getId(), new ClassificaRiga(s));
        }

        // Scorri tutte le partite
        for (Partita p : torneo.getPartite()) {
            if (p.getStato() == StatoPartita.PLAYED) {
                ClassificaRiga casa = mappaClassifica.get(p.getTeamHome().getId());
                ClassificaRiga ospite = mappaClassifica.get(p.getTeamAway().getId());

                // CONTROLLO DI SICUREZZA:
                // Se una delle due squadre non è più nel torneo, saltiamo questa partita
                if (casa == null || ospite == null) {
                    continue; 
                }

                // Aggiorna statistiche
                casa.setGiocate(casa.getGiocate() + 1);
                ospite.setGiocate(ospite.getGiocate() + 1);
                casa.setGolFatti(casa.getGolFatti() + p.getGoalsHome());
                casa.setGolSubiti(casa.getGolSubiti() + p.getGoalsAway());
                ospite.setGolFatti(ospite.getGolFatti() + p.getGoalsAway());
                ospite.setGolSubiti(ospite.getGolSubiti() + p.getGoalsHome());

                // Logica punti
                if (p.getGoalsHome() > p.getGoalsAway()) {
                    casa.setPunti(casa.getPunti() + 3);
                    casa.setVinte(casa.getVinte() + 1);
                    ospite.setPerse(ospite.getPerse() + 1);
                } else if (p.getGoalsHome() < p.getGoalsAway()) {
                    ospite.setPunti(ospite.getPunti() + 3);
                    ospite.setVinte(ospite.getVinte() + 1);
                    casa.setPerse(casa.getPerse() + 1);
                } else {
                    casa.setPunti(casa.getPunti() + 1);
                    ospite.setPunti(ospite.getPunti() + 1);
                    casa.setPareggiate(casa.getPareggiate() + 1);
                    ospite.setPareggiate(ospite.getPareggiate() + 1);
                }
            }
        }

        // 3. Trasforma in lista
        List<ClassificaRiga> classifica = new ArrayList<>(mappaClassifica.values());

        // 4. Ordina la lista
        java.util.Collections.sort(classifica, new java.util.Comparator<ClassificaRiga>() {
            @Override
            public int compare(ClassificaRiga a, ClassificaRiga b) {
                if (b.getPunti() != a.getPunti()) {
                    return b.getPunti() - a.getPunti();
                } else {
                    int diffA = a.getGolFatti() - a.getGolSubiti();
                    int diffB = b.getGolFatti() - b.getGolSubiti();
                    return diffB - diffA;
                }
            }
        });

        return classifica;
    }
    
    
    @Transactional
    public void aggiungiSquadra(Long torneoId, Long squadraId) {
        Torneo torneo = torneoRepository.findById(torneoId).orElseThrow();
        Squadra squadra = squadraService.findById(squadraId);
        if (!torneo.getSquadre().contains(squadra)) {
            torneo.getSquadre().add(squadra);
            torneoRepository.save(torneo);
        }
    }
    
    @Transactional
    public void rimuoviSquadra(Long torneoId, Long squadraId) {
        Torneo torneo = torneoRepository.findById(torneoId).orElseThrow();
        if (torneo.getSquadre() != null) {
            torneo.getSquadre().removeIf(s -> s.getId().equals(squadraId));
            torneoRepository.save(torneo);
        }
    }
    
    
  

    public void rimuoviSquadraEPartiteCorrelate(Long torneoId, Long squadraId) {
        Torneo torneo = this.findById(torneoId);
        Squadra squadra = this.squadraService.findById(squadraId);

        if (torneo != null && squadra != null) {
            // 1. Rimuove la squadra dal torneo (tabella di join)
            torneo.getSquadre().remove(squadra);

            // 2. Trova e rimuove dal database tutte le partite che coinvolgono questa squadra nel torneo
            List<Partita> partiteDaEliminare = new ArrayList<>();
            for (Partita p : torneo.getPartite()) {
                if ((p.getTeamHome() != null && p.getTeamHome().getId().equals(squadraId)) ||
                    (p.getTeamAway() != null && p.getTeamAway().getId().equals(squadraId))) {
                    partiteDaEliminare.add(p);
                }
            }

            // Le rimuove dalla collezione del torneo
            torneo.getPartite().removeAll(partiteDaEliminare);

            // Salva il torneo aggiornato
            this.save(torneo);

            // 3. Cancella fisicamente le partite dal database in modo che scompaiano del tutto
            partitaRepository.deleteAll(partiteDaEliminare);
        }
    }
}