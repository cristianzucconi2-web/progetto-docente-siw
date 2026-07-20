package it.uniroma3.siw.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import it.uniroma3.siw.model.Credentials;
import it.uniroma3.siw.model.Squadra;
import it.uniroma3.siw.service.CredentialsService;
import it.uniroma3.siw.service.GiocatoreService;
import it.uniroma3.siw.service.SquadraService;
import jakarta.validation.Valid;

@Controller
public class SquadraController {
    @Autowired private SquadraService squadraService;
    @Autowired private CredentialsService credentialsService;
    @Autowired private GiocatoreService giocatoreService;



    @GetMapping("/squadre")
    public String getSquadre(Model model) {
    	model.addAttribute("squadre", squadraService.findAll());
        long count = this.squadraService.count();
        model.addAttribute("count", count);
        
        this.addCredentialsToModel(model); // Chiamata esplicita, sai cosa sta succedendo
        return "squadre.html";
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

    @GetMapping("/squadra/{id}")
    public String getSquadra(@PathVariable("id") Long id, Model model) {
        model.addAttribute("squadra", squadraService.findById(id));
        this.addCredentialsToModel(model); // <--- AGGIUNGI QUESTA RIGA
        
        Squadra squadra = squadraService.findById(id);
        long count = squadra.getGiocatori().size();
        long countAttaccanti = squadra.getGiocatori().stream()
                .filter(g -> "Attaccante".equals(g.getRuolo()))
                .count();
        model.addAttribute("count", countAttaccanti);
        
        
        return "squadra.html";
    }
    
 

 /* 1. ELENCO
    @GetMapping("/admin/gestioneSquadre")
    public String gestioneSquadre(Model model) {
        model.addAttribute("squadre", squadraService.findAll());
        return "admin/gestioneSquadre";
    }
    */
    // 4. ELIMINAZIONE
    @PostMapping("/admin/eliminaSquadra/{id}")
    public String eliminaSquadra(@PathVariable Long id) {
        squadraService.deleteById(id);
        return "redirect:/squadre";
    }

    // 2. NUOVA (GET + POST)
    @GetMapping("/admin/nuovaSquadra")
    public String formNuovaSquadra(Model model) {
        model.addAttribute("squadra", new Squadra());
        return "admin/squadraForm";
    }

    @PostMapping("/admin/nuovaSquadra")
    public String salvaNuovaSquadra(@Valid @ModelAttribute Squadra squadra, BindingResult result) {
        if (result.hasErrors()) return "admin/squadraForm";
        squadraService.save(squadra);
        return "redirect:/squadre";
    }

    // 3. MODIFICA (GET + POST)
    @GetMapping("/admin/modificaSquadra/{id}")
    public String formModificaSquadra(@PathVariable Long id, Model model) {
        model.addAttribute("squadra", squadraService.findById(id));
        return "admin/modificaSquadra";
    }

    @PostMapping("/admin/modificaSquadra/{id}")
    public String salvaModificaSquadra(@Valid @ModelAttribute Squadra squadra, BindingResult result, @PathVariable Long id) {
        if (result.hasErrors()) return "admin/modificaSquadra";
        squadra.setId(id);
        squadraService.save(squadra);
        return "redirect:/squadre";
    }

    // Serve l'immagine della squadra (bytea dal DB)
    @GetMapping("/squadra/{id}/immagine")
    @ResponseBody
    public ResponseEntity<byte[]> getImmagineSquadra(@PathVariable Long id) {
        Squadra squadra = squadraService.findById(id);
        if (squadra == null || squadra.getImageData() == null) {
            return ResponseEntity.notFound().build();
        }
        HttpHeaders headers = new HttpHeaders();
        String contentType = squadra.getImageContentType() != null ? squadra.getImageContentType() : "image/jpeg";
        headers.setContentType(MediaType.parseMediaType(contentType));
        return new ResponseEntity<>(squadra.getImageData(), headers, HttpStatus.OK);
    }
     
    }
