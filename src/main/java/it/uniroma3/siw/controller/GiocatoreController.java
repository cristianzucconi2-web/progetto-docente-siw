package it.uniroma3.siw.controller;

import org.springframework.beans.factory.annotation.Autowired;


import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import it.uniroma3.siw.model.Credentials;
import it.uniroma3.siw.model.Giocatore;
import it.uniroma3.siw.service.CredentialsService;
import it.uniroma3.siw.service.GiocatoreService;
import it.uniroma3.siw.service.SquadraService;
import jakarta.validation.Valid;


@Controller
public class GiocatoreController {
	
	    @Autowired private GiocatoreService giocatoreService;
	    @Autowired private CredentialsService credentialsService;
	    @Autowired private SquadraService squadraService;


	    @GetMapping("/giocatori")
	    public String getGiocatori(Model model) {
	        model.addAttribute("giocatori", giocatoreService.findAll());
	        this.addCredentialsToModel(model); // Chiamata esplicita, sai cosa sta succedendo
	        return "giocatori.html";
	    }

	    @GetMapping("/giocatore/{id}")
	    public String getGiocatore(@PathVariable("id") Long id, Model model) {
	        model.addAttribute("giocatore", giocatoreService.findById(id));
	        this.addCredentialsToModel(model); // Chiamata esplicita
	        return "giocatore.html";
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
	    
	    
	 // FORM CREAZIONE (Admin)
	    @GetMapping("/admin/nuovoGiocatore")
	    public String formNuovoGiocatore(Model model) {
	        model.addAttribute("giocatore", new Giocatore());
	        model.addAttribute("squadre", squadraService.findAll()); // Serve per la SELECT
	        return "admin/giocatoreForm";
	    }


	    @PostMapping("/admin/nuovoGiocatore")
	    public String salvaGiocatore(@Valid @ModelAttribute Giocatore giocatore, BindingResult result, Model model) {
	        if (result.hasErrors()) {
	            model.addAttribute("squadre", squadraService.findAll());
	            return "admin/giocatoreForm";
	        }
	        giocatoreService.save(giocatore);
	        // Usiamo l'ID della squadra associata al giocatore appena salvato
	        return "redirect:/squadra/" + giocatore.getSquadra().getId();
	    }

	    
	 // 3. MODIFICA (GET + POST)
	    @GetMapping("/admin/modificaGiocatore/{id}")
	    public String formModificaGiocatore(@PathVariable Long id, Model model) {
	        model.addAttribute("giocatore", giocatoreService.findById(id));
	        model.addAttribute("squadre", squadraService.findAll()); // Fondamentale per la select
	        return "admin/modificaGiocatore";
	    }


	    @PostMapping("/admin/modificaGiocatore/{id}")
	    public String salvaModificaGiocatore(@Valid @ModelAttribute Giocatore giocatore, 
	                                         BindingResult result, 
	                                         @PathVariable Long id, 
	                                         Model model) {
	        if (result.hasErrors()) {
	            model.addAttribute("squadre", squadraService.findAll());
	            return "admin/modificaGiocatore";
	        }
	        giocatore.setId(id);
	        giocatoreService.save(giocatore);
	        // Usiamo l'ID della squadra associata al giocatore salvato
	        return "redirect:/squadra/" + giocatore.getSquadra().getId();
	    }

	    @PostMapping("/admin/eliminaGiocatore/{id}")
	    public String eliminaGiocatore(@PathVariable Long id) {
	        // Recuperiamo il giocatore per sapere a quale squadra appartiene
	        Giocatore giocatore = giocatoreService.findById(id);
	        Long squadraId = giocatore.getSquadra().getId();
	        
	        giocatoreService.deleteById(id);
	        
	        // Torniamo alla pagina di dettaglio della squadra
	        return "redirect:/squadra/" + squadraId;
	    }
	}


