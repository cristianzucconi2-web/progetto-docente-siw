	package it.uniroma3.siw.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;


import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import it.uniroma3.siw.service.TorneoService;
import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import it.uniroma3.siw.exception.RisorsaNonTrovataException;
import it.uniroma3.siw.model.ClassificaRiga;
import it.uniroma3.siw.model.Credentials;
import it.uniroma3.siw.model.Torneo;
import it.uniroma3.siw.service.CredentialsService;
import it.uniroma3.siw.service.SquadraService;



@Controller
public class TorneoController {
    @Autowired private TorneoService torneoService;
    @Autowired private CredentialsService credentialsService;
    @Autowired private SquadraService squadraService;


    @GetMapping("/tornei")
    public String getTornei(Model model) {
        model.addAttribute("tornei", torneoService.findAll());
        this.addCredentialsToModel(model); // Chiamata esplicita, sai cosa sta succedendo
        long count = this.torneoService.count();
        model.addAttribute("count", count);
        return "tornei.html";
    }

    @GetMapping("/torneo/{id}")
    public String getTorneo(@PathVariable("id") Long id, Model model) {
    	Torneo torneo = torneoService.findById(id);
        if (torneo == null) throw new RisorsaNonTrovataException("Torneo", id);
        
        // CONTROLLO AUTOMATICO: se non ci sono partite, le genera
        if (torneo.getPartite() == null || torneo.getPartite().isEmpty()) {
            torneoService.generaCalendario(id);
            // Ricarichiamo il torneo dopo la generazione
            torneo = torneoService.findById(id);
        }
        Torneo torneo2 = this.torneoService.findById(id);
        long count = torneo2.getSquadre().size();
        
        long numeroPartite = torneo2.getPartite().size();
        
        model.addAttribute("classifica", torneoService.calcolaClassifica(id));
        model.addAttribute("torneo", torneoService.findById(id));
        model.addAttribute("tutteLeSquadre", squadraService.findAll());
        
        model.addAttribute("count", count);
        model.addAttribute("numeroPartite", numeroPartite);


        
        this.addCredentialsToModel(model); // Chiamata esplicita
        return "torneo.html";
    }

    // Metodo helper: resta nel controller, quindi vedi esattamente cosa fa
    private void addCredentialsToModel(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && !(authentication instanceof AnonymousAuthenticationToken)) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            Credentials credentials = credentialsService.getCredentials(userDetails.getUsername());
            model.addAttribute("credentials", credentials);
        }
    }
    
    
    
    @GetMapping("/admin/nuovoTorneo")			//@PreAuthorize("hasAuthority('ADMIN')") // Solo chi ha il ruolo ADMIN può accedere
    public String formNuovoTorneo(Model model) {
        model.addAttribute("torneo", new Torneo());
        model.addAttribute("squadre", squadraService.findAll()); // Passiamo tutte le squadre
        return "admin/torneoForm.html";
    }
    
    
    @PostMapping("/admin/nuovoTorneo")
    public String salvaTorneo(@Valid @ModelAttribute("torneo") Torneo torneo, 
                              BindingResult bindingResult, 
                              Model model) {
        
        // Se ci sono errori (es. nome mancante), ricarica la pagina del form
        if (bindingResult.hasErrors()) {
            model.addAttribute("squadre", squadraService.findAll()); 
            return "admin/torneoForm";
        }
        
        // 1. Salva il torneo (restituisce void)
        torneoService.save(torneo);
        
        // 2. Genera il calendario (se il service ha bisogno dell'ID, lo prendiamo dal torneo appena salvato)
        if (torneo.getId() != null) {
            torneoService.generaCalendario(torneo.getId());
            return "redirect:/tornei";     // oppure return "redirect:/torneo/" + torneo.getId();
        }
        
        // Se per caso l'ID non fosse disponibile subito, torna alla lista dei tornei
        return "redirect:/tornei";
    }
    
    
  /*  
    @GetMapping("/admin/gestioneTornei")
    public String gestioneTornei(Model model) {
        // Passiamo al modello la lista di tutti i tornei presenti nel database
        model.addAttribute("tornei", this.torneoService.findAll()); 
        return "admin/gestioneTorneo";
    }
    
    */
    @PostMapping("/admin/eliminaTorneo/{id}")
    public String eliminaTorneo(@PathVariable Long id) {
        torneoService.deleteById(id);
        return "redirect:/tornei";
    }
    
    
 // 1. Carica il form pre-compilato con i dati del torneo
    @GetMapping("/admin/modificaTorneo/{id}")
    public String formModificaTorneo(@PathVariable Long id, Model model) {
        model.addAttribute("torneo", torneoService.findById(id));
        return "admin/modificaTorneo.html"; // Usiamo lo stesso form del nuovo torneo!
    }

    // 2. Salva le modifiche
    @PostMapping("/admin/modificaTorneo/{id}")
    public String salvaModificaTorneo(@Valid @ModelAttribute("torneo") Torneo torneo, 
                                      BindingResult bindingResult, 
                                      @PathVariable Long id) {
        if (bindingResult.hasErrors()) {
            return "admin/modificaTorneo.html";
        }
        // Assicurati che l'ID sia corretto prima di salvare
        torneo.setId(id);
        torneoService.save(torneo);
        return "redirect:/tornei";
    }
    
    @PostMapping("/admin/torneo/{id}/aggiungiSquadra")
    public String aggiungiSquadra(@PathVariable Long id, @RequestParam Long squadraId) {
        torneoService.aggiungiSquadra(id, squadraId);
        torneoService.generaCalendario(id);
        return "redirect:/torneo/" + id;
    }

    @PostMapping("/admin/torneo/{id}/rimuoviSquadra/{squadraId}")
    public String rimuoviSquadra(@PathVariable Long id, @PathVariable Long squadraId) {
       // torneoService.rimuoviSquadra(id, squadraId);
    	torneoService.rimuoviSquadraEPartiteCorrelate(id, squadraId);   
    	//     torneoService.generaCalendario(id);
        return "redirect:/torneo/" + id;
    }
    
    
 // Questo serve la pagina HTML (il contenitore)
    @GetMapping("/tornei/{id}/classifica-react")
    public String getClassificaReact(@PathVariable Long id, Model model) {
        Torneo torneo = torneoService.findById(id);
        if (torneo == null) return "redirect:/tornei";
        model.addAttribute("torneo", torneo);
        return "react-classifica.html"; // Dovrai creare questo file in /templates
    }

    // Questo fornisce i dati JSON per React
    @GetMapping(value = "/api/tornei/{id}/classifica-data", produces = "application/json")
    @ResponseBody
    public List<Map<String, Object>> getClassificaData(@PathVariable Long id) {
        List<ClassificaRiga> classifica = torneoService.calcolaClassifica(id);
        List<Map<String, Object>> listaPulita = new ArrayList<>();

        for (ClassificaRiga r : classifica) {
            Map<String, Object> riga = new HashMap<>();
            riga.put("nomeSquadra", r.getSquadra().getNome());
            riga.put("squadraNome", r.getSquadra().getNome());
            riga.put("punti", r.getPunti());
            riga.put("giocate", r.getGiocate());
            riga.put("vinte", r.getVinte());
            riga.put("pareggiate", r.getPareggiate());
            riga.put("perse", r.getPerse());
            riga.put("golFatti", r.getGolFatti());
            riga.put("golSubiti", r.getGolSubiti());
            listaPulita.add(riga);
        }
        return listaPulita;
    }

    // Serve l'immagine del torneo (bytea dal DB)
    @GetMapping("/torneo/{id}/immagine")
    @ResponseBody
    public ResponseEntity<byte[]> getImmagineTorneo(@PathVariable Long id) {
        Torneo torneo = torneoService.findById(id);
        if (torneo == null || torneo.getImageData() == null) {
            return ResponseEntity.notFound().build();
        }
        HttpHeaders headers = new HttpHeaders();
        String contentType = torneo.getImageContentType() != null ? torneo.getImageContentType() : "image/jpeg";
        headers.setContentType(MediaType.parseMediaType(contentType));
        return new ResponseEntity<>(torneo.getImageData(), headers, HttpStatus.OK);
    }
    
    // Alias per l'api
    @GetMapping("/api/tornei/{id}/immagine")
    @ResponseBody
    public ResponseEntity<byte[]> getImmagineTorneoApi(@PathVariable Long id) {
        return getImmagineTorneo(id);
    }
    
}