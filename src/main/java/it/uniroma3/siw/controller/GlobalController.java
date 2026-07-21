package it.uniroma3.siw.controller;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
/*import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import it.uniroma3.siw.service.TorneoService;


import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;


import it.uniroma3.siw.model.Credentials;
import it.uniroma3.siw.service.CredentialsService;

@ControllerAdvice
public class GlobalController {

    @Autowired
    private CredentialsService credentialsService;

    @ModelAttribute("credentials")
    public Credentials getCredentials() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && !(authentication instanceof AnonymousAuthenticationToken)) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            return credentialsService.getCredentials(userDetails.getUsername());
        }
        return null;
    }
}


 @ModelAttribute("count")
    public Long getCredentials() {
    	return squadraService.count();
        
    }
    
*/