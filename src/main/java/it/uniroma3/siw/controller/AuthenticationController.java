	package it.uniroma3.siw.controller;
	
	import org.slf4j.Logger;

	import org.slf4j.LoggerFactory;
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
	import org.springframework.web.bind.annotation.PostMapping;
	
	import it.uniroma3.siw.model.Credentials;
	import it.uniroma3.siw.model.User;
	import it.uniroma3.siw.service.CredentialsService;
	import it.uniroma3.siw.service.UserService;
	import jakarta.validation.Valid;
	
	import java.util.ArrayList;
	import java.util.List;
	
	@Controller
	public class AuthenticationController {
	
	    @Autowired
	    private CredentialsService credentialsService;
	    @Autowired 
	    private UserService userService;
	
	    /* GET DELLA HOME PAGE */
	    @GetMapping(value = "/") 
	    public String index(Model model) {
	        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
	        if (!(authentication instanceof AnonymousAuthenticationToken)) {
	            UserDetails userDetails = (UserDetails)authentication.getPrincipal();
	            Credentials credentials = credentialsService.getCredentials(userDetails.getUsername());
	            model.addAttribute("credentials", credentials);
	        }
	        return "index.html";
	    }
	
	    /* GET DELLA PAGINA DI LOGIN */
	    @GetMapping(value = "/login") 
	    public String showLoginForm(Model model) {
	        return "login.html";
	    }
	
	    /* REGISTRAZIONE USER */
	    @GetMapping(value = "/register") 
	    public String showRegisterForm(Model model) {
	        model.addAttribute("user", new User());
	        model.addAttribute("credentials", new Credentials());
	        return "register.html";
	    }
	
	    @PostMapping(value = { "/register" })
	    public String registerUser(@Valid @ModelAttribute User user, BindingResult userBindingResult, 
	                               @Valid @ModelAttribute Credentials credentials, BindingResult credentialsBindingResult,
	                               Model model) {
	
	        if(!userBindingResult.hasErrors() && !credentialsBindingResult.hasErrors()) {
	            userService.saveUser(user);   
	            credentials.setUser(user);
	            credentialsService.saveCredentials(credentials);
	            return "login.html";
	        }
	        return "register.html";
	    }
	
	    /* GESTIONE POST-LOGIN */
	 /*   @GetMapping(value = "/success")
	    public String defaultAfterLogin(Model model) {
	        UserDetails userDetails = (UserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();    // uguale a quella sopra
	        Credentials credentials = credentialsService.getCredentials(userDetails.getUsername());
	        
	        if (credentials.getRole().equals(Credentials.ADMIN_ROLE)) {
	            return "admin/index.html"; // Pagina dedicata all'admin
	        }
	        return "index.html";
	    } */
	    
	    @GetMapping(value = "/success")
	    public String defaultAfterLogin(Model model) {
	        UserDetails userDetails = (UserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
	        Credentials credentials = credentialsService.getCredentials(userDetails.getUsername());
	        
	        // Passi sempre le credenziali, così la vista sa tutto di chi è loggato
	        model.addAttribute("credentials", credentials);
	        
	        // Se è ADMIN, aggiungi un attributo specifico per "marchiare" la vista
	        if (credentials.getRole().equals(Credentials.ADMIN_ROLE)) {
	            model.addAttribute("isAdmin", true);
	        } else {
	            model.addAttribute("isAdmin", false);
	        }
	        	
	        return "index.html"; // Usi la stessa pagina per tutti
	    }
	    
	    
	    
}