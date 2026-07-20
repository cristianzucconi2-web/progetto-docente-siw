package it.uniroma3.siw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import it.uniroma3.siw.model.Credentials;
import it.uniroma3.siw.model.Giocatore;
import it.uniroma3.siw.model.Partita;
import it.uniroma3.siw.model.Partita.StatoPartita;
import it.uniroma3.siw.model.Torneo;
import it.uniroma3.siw.service.ArbitroService;
import it.uniroma3.siw.service.CommentoService;
import it.uniroma3.siw.service.CredentialsService;
import it.uniroma3.siw.service.PartitaService;
import it.uniroma3.siw.service.SquadraService;
import it.uniroma3.siw.service.TorneoService;
import jakarta.validation.Valid;
@Controller
public class PartitaController {

    @Autowired private PartitaService partitaService;
    @Autowired private SquadraService squadraService;
    @Autowired private CredentialsService credentialsService;
    @Autowired private TorneoService torneoService;
    @Autowired private ArbitroService arbitroService;


    @GetMapping("/partita/{id}")
    public String getPartita(@PathVariable("id") Long id, Model model) {
        model.addAttribute("partita", partitaService.findById(id));
        this.addCredentialsToModel(model); // Necessario per ownership commenti e azioni admin
        return "partita";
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
    
 // GET: Mostra il form
    @GetMapping("/admin/nuovaPartita/{torneoId}")
    public String formNuovaPartita(@PathVariable Long torneoId, Model model) {
        Partita p = new Partita();
        p.setTorneo(torneoService.findById(torneoId));
        model.addAttribute("partita", p);
        model.addAttribute("squadre", torneoService.trovaSquadreTorneo(torneoId));
        model.addAttribute("arbitri", arbitroService.findAll());
        return "admin/partitaForm";
    }

    // POST: Salva la nuova partita
    @PostMapping("/admin/nuovaPartita")
    public String salvaNuovaPartita(@Valid @ModelAttribute Partita partita, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("squadre", torneoService.trovaSquadreTorneo(partita.getTorneo().getId()));
            return "admin/partitaForm";
        }
        partita.setStato(StatoPartita.SCHEDULED); // Stato iniziale
        partitaService.save(partita);
        return "redirect:/torneo/" + partita.getTorneo().getId();
    }

    @PostMapping("/admin/eliminaPartita/{id}")
    public String eliminaPartita(@PathVariable Long id) {
        Partita partita = partitaService.findById(id);
        Long torneoId = partita.getTorneo().getId();
        partitaService.deleteById(id);
        return "redirect:/torneo/" + torneoId;
    }
    
 // GET: Mostra il form per inserire il risultato
    @GetMapping("/admin/modificaPartita/{id}")
    public String formRisultato(@PathVariable Long id, Model model) {
        model.addAttribute("partita", partitaService.findById(id));
        return "admin/modificaPartita.html";
    }

 // Modifica la rotta nel controller per allinearla all'HTML
    @PostMapping("/admin/modificaPartita/{id}")
    public String salvaRisultato(@ModelAttribute Partita partita, @PathVariable Long id) {
        Partita pDb = partitaService.findById(id);
        
        pDb.setGoalsHome(partita.getGoalsHome());
        pDb.setGoalsAway(partita.getGoalsAway());
        pDb.setStato(StatoPartita.PLAYED);
        
        partitaService.save(pDb);
        
        return "redirect:/torneo/" + pDb.getTorneo().getId();
    }
    
}
