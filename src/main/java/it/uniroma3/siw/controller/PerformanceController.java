package it.uniroma3.siw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import it.uniroma3.siw.model.Credentials;
import it.uniroma3.siw.model.Torneo;
import it.uniroma3.siw.service.CredentialsService;
import it.uniroma3.siw.service.TorneoService;

import jakarta.persistence.EntityManager;
import java.util.List;

@Controller
public class PerformanceController {

    @Autowired
    private TorneoService torneoService;

    @Autowired
    private CredentialsService credentialsService;

    @Autowired
    private EntityManager entityManager; // Iniezione dell'EntityManager per pulire la cache

    @GetMapping("/admin/performance")
    public String showPerformancePage(@RequestParam(value = "torneoId", required = false) Long torneoId, Model model) {
        List<Torneo> tornei = torneoService.findAll();
        model.addAttribute("tornei", tornei);
        this.addCredentialsToModel(model);

        if (tornei.isEmpty()) {
            model.addAttribute("error", "Nessun torneo presente nel database per eseguire il test.");
            return "admin/performance";
        }

        Long targetId = (torneoId != null) ? torneoId : tornei.get(0).getId();
        model.addAttribute("selectedTorneoId", targetId);
        
        Torneo selectedTorneo = torneoService.findById(targetId);
        model.addAttribute("selectedTorneoNome", selectedTorneo != null ? selectedTorneo.getNome() : "");

        // Riscaldamento Hibernate (Warm-up)
        for (int i = 0; i < 3; i++) {
            torneoService.findById(targetId);
            torneoService.findByIdEagerLoad(targetId);
            torneoService.findByIdOptimized(targetId);
            torneoService.findByIdEntityGraph(targetId);
        }
        entityManager.clear(); // Pulizia dopo il riscaldamento


        int iterations = 10;

        // 1. Strategia A: LAZY (Carica solo Torneo)
        long startLazy = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            entityManager.clear(); // Svuota la L1 cache
            Torneo t = torneoService.findById(targetId);
            if (t != null) {
                String nome = t.getNome(); // Non accede alle relazioni lazy
            }
        }
        long endLazy = System.nanoTime();
        double avgLazy = ((endLazy - startLazy) / (double) iterations) / 1_000_000.0;
        entityManager.clear();

        // 2. Strategia B: EAGER reale (EntityGraph type LOAD -> query aggiuntiva immediata)
        long startEager = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            entityManager.clear(); // Svuota la L1 cache
            Torneo t = torneoService.findByIdEagerLoad(targetId);
            if (t != null) {
                int sizePartite = t.getPartite().size(); // Già caricate eagerly, solo lettura
            }
        }
        long endEager = System.nanoTime();
        double avgEager = ((endEager - startEager) / (double) iterations) / 1_000_000.0;
        entityManager.clear();

        // 3. Strategia C: JOIN FETCH
        long startJoin = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            entityManager.clear(); // Svuota la L1 cache
            Torneo t = torneoService.findByIdOptimized(targetId);
            if (t != null) {
                int sizePartite = t.getPartite().size(); // Relazione già join-fetchata
            }
        }
        long endJoin = System.nanoTime();
        double avgJoin = ((endJoin - startJoin) / (double) iterations) / 1_000_000.0;
        entityManager.clear();

        // 4. Strategia D: EntityGraph
        long startGraph = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            entityManager.clear(); // Svuota la L1 cache
            Torneo t = torneoService.findByIdEntityGraph(targetId);
            if (t != null) {
                int sizePartite = t.getPartite().size(); // Relazione già caricata via EntityGraph
            }
        }
        long endGraph = System.nanoTime();
        double avgGraph = ((endGraph - startGraph) / (double) iterations) / 1_000_000.0;

        model.addAttribute("lazyTime", String.format(java.util.Locale.US, "%.2f", avgLazy));
        model.addAttribute("eagerTime", String.format(java.util.Locale.US, "%.2f", avgEager));
        model.addAttribute("joinTime", String.format(java.util.Locale.US, "%.2f", avgJoin));
        model.addAttribute("graphTime", String.format(java.util.Locale.US, "%.2f", avgGraph));
        
        double maxTime = Math.max(Math.max(avgLazy, avgEager), Math.max(avgJoin, avgGraph));
        double lazyWidth = (maxTime > 0) ? (avgLazy * 100.0 / maxTime) : 0.0;
        double eagerWidth = (maxTime > 0) ? (avgEager * 100.0 / maxTime) : 0.0;
        double joinWidth = (maxTime > 0) ? (avgJoin * 100.0 / maxTime) : 0.0;
        double graphWidth = (maxTime > 0) ? (avgGraph * 100.0 / maxTime) : 0.0;

        model.addAttribute("lazyWidth", String.format(java.util.Locale.US, "%.1f", lazyWidth));
        model.addAttribute("eagerWidth", String.format(java.util.Locale.US, "%.1f", eagerWidth));
        model.addAttribute("joinWidth", String.format(java.util.Locale.US, "%.1f", joinWidth));
        model.addAttribute("graphWidth", String.format(java.util.Locale.US, "%.1f", graphWidth));

        // Etichette e colori calcolati in base ai tempi misurati, non fissi
        double minTime = Math.min(Math.min(avgLazy, avgEager), Math.min(avgJoin, avgGraph));
        model.addAttribute("lazyLabel", labelFor(avgLazy, minTime, maxTime));
        model.addAttribute("eagerLabel", labelFor(avgEager, minTime, maxTime));
        model.addAttribute("joinLabel", labelFor(avgJoin, minTime, maxTime));
        model.addAttribute("graphLabel", labelFor(avgGraph, minTime, maxTime));

        model.addAttribute("lazyBarClass", barClassFor(avgLazy, minTime, maxTime));
        model.addAttribute("eagerBarClass", barClassFor(avgEager, minTime, maxTime));
        model.addAttribute("joinBarClass", barClassFor(avgJoin, minTime, maxTime));
        model.addAttribute("graphBarClass", barClassFor(avgGraph, minTime, maxTime));

        double miglioramento = (avgEager > 0) ? ((avgEager - avgJoin) / avgEager) * 100.0 : 0.0;
        boolean isPeggioramento = miglioramento < 0;
        model.addAttribute("miglioramento", String.format(java.util.Locale.US, "%.1f", Math.abs(miglioramento)));
        model.addAttribute("miglioramentoLabel", isPeggioramento ? "Peggioramento" : "Miglioramento");
        model.addAttribute("miglioramentoSegno", isPeggioramento ? "peggio" : "meglio");

        return "admin/performance";
    }

    private String labelFor(double value, double minTime, double maxTime) {
        if (value == minTime) return "FAST";
        if (value == maxTime) return "SLOW";
        return "OK";
    }

    private String barClassFor(double value, double minTime, double maxTime) {
        if (value == minTime) return "bar-optimal";
        if (value == maxTime) return "bar-worst";
        return "bar-neutral";
    }

    private void addCredentialsToModel(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && !(authentication instanceof AnonymousAuthenticationToken)) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            Credentials credentials = credentialsService.getCredentials(userDetails.getUsername());
            model.addAttribute("credentials", credentials);
        }
    }
}