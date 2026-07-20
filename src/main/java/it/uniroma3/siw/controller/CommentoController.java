package it.uniroma3.siw.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;

import it.uniroma3.siw.model.Commento;
import it.uniroma3.siw.model.Credentials;
import it.uniroma3.siw.model.User;
import it.uniroma3.siw.repository.UserRepository;
import it.uniroma3.siw.service.CommentoService;
import it.uniroma3.siw.service.CredentialsService;
import it.uniroma3.siw.service.PartitaService;

		@Controller
	    public class CommentoController {

	        @Autowired private CommentoService commentoService;
	        @Autowired private PartitaService partitaService;
	        @Autowired private CredentialsService credentialService;
	        @Autowired private UserRepository userRepository; // Ti serve per trovare lo User

	        @PostMapping("/partita/{id}/commento")
	        public String aggiungiCommento(@PathVariable("id") Long id, 
	                                       @RequestParam("testo") String testo) {
	            
	            // 1. Prendi lo username dalla sessione
	            String username = SecurityContextHolder.getContext().getAuthentication().getName();
	            
	            // 2. RECUPERA LE CREDENZIALI (Non cercare per email, cerca per username!)
	            Credentials credentials = credentialService.getCredentials(username);
	            User autore = credentials.getUser(); // Questa è la relazione corretta!
	            
	            // 3. Salvataggio sicuro
	            if (autore != null) {
	                Commento nuovoCommento = new Commento();
	                nuovoCommento.setTesto(testo);
	                nuovoCommento.setAutore(autore); // Ora autore è l'oggetto User reale
	                nuovoCommento.setPartita(partitaService.findById(id));
	                commentoService.save(nuovoCommento);
	            }
	            
	            return "redirect:/partita/" + id;
	        }
	        
	        
	        @GetMapping("/commento/modifica/{id}")
	        public String formModificaCommento(@PathVariable Long id, Model model) {
	        	
	            String username = SecurityContextHolder.getContext().getAuthentication().getName();
	            Credentials credentials = credentialService.getCredentials(username);
	            User utenteLoggato = credentials.getUser(); 
	            Commento commento = commentoService.findById(id);
	            // Sicurezza ownership
	            if (!commento.getAutore().getId().equals(utenteLoggato.getId())) {
	                return "redirect:/";
	            }
	            model.addAttribute("commento", commento);
	            return "modificaCommento.html";
	            
	        }
	        @PostMapping("/commento/modifica/{id}")
	        public String salvaModificaCommento(@PathVariable Long id, @RequestParam String testo) {
	            // 1. Recupera lo username dalla sessione (è il modo standard)
	            String username = SecurityContextHolder.getContext().getAuthentication().getName();
	            
	            // 2. Recupera l'utente autenticato tramite il service delle credenziali
	            Credentials credentials = credentialService.getCredentials(username);
	            User utenteLoggato = credentials.getUser(); 
	            
	            // 3. Recupera il commento dal database
	            Commento commento = commentoService.findById(id);
	            
	            // 4. Sicurezza Ownership: confronta l'autore del commento con l'utente loggato
	            // Confrontiamo gli ID per essere certi al 100% che siano la stessa persona
	            if (commento.getAutore().getId().equals(utenteLoggato.getId())) {
	                commento.setTesto(testo);
	                commentoService.save(commento);
	            }
	            
	            // 5. Redirect alla partita
	            return "redirect:/partita/" + commento.getPartita().getId();
	        }
	         
	        @PostMapping("/commento/elimina/{id}")
	        public String eliminaCommento(@PathVariable Long id) {
	            String username = SecurityContextHolder.getContext().getAuthentication().getName();
	            Credentials credentials = credentialService.getCredentials(username);
	            User utenteLoggato = credentials.getUser();
	            Commento commento = commentoService.findById(id);

	            // Verifica: Admin O Autore
	            if (credentials.getRole().equals("ADMIN") || commento.getAutore().getId().equals(utenteLoggato.getId())) {
	                commentoService.deleteById(id);
	            }
	            
	            return "redirect:/partita/" + commento.getPartita().getId();
	        }
	        
	        
		}
