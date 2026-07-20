package it.uniroma3.siw.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import it.uniroma3.siw.model.Arbitro;
import it.uniroma3.siw.service.ArbitroService;
import jakarta.validation.Valid;

@Controller
public class AdminController {

    @Autowired
    private ArbitroService arbitroService;

    // Home admin
    @GetMapping("/admin")
    public String adminHome() {
        return "admin/home.html";
    }

    // ========================
    // CRUD ARBITRI
    // ========================

    @GetMapping("/admin/arbitri")
    public String listaArbitri(Model model) {
        model.addAttribute("arbitri", arbitroService.findAll());
        return "admin/arbitriList";
    }

    @GetMapping("/admin/nuovoArbitro")
    public String formNuovoArbitro(Model model) {
        model.addAttribute("arbitro", new Arbitro());
        return "admin/arbitroForm";
    }

    @PostMapping("/admin/nuovoArbitro")
    public String salvaNuovoArbitro(@Valid @ModelAttribute Arbitro arbitro, BindingResult result) {
        if (result.hasErrors()) {
            return "admin/arbitroForm";
        }
        arbitroService.save(arbitro);
        return "redirect:/admin/arbitri";
    }

    @GetMapping("/admin/modificaArbitro/{id}")
    public String formModificaArbitro(@PathVariable Long id, Model model) {
        Arbitro arbitro = arbitroService.findById(id);
        if (arbitro == null) return "redirect:/admin/arbitri";
        model.addAttribute("arbitro", arbitro);
        return "admin/arbitroForm";
    }

    @PostMapping("/admin/modificaArbitro/{id}")
    public String salvaModificaArbitro(@Valid @ModelAttribute Arbitro arbitro,
                                       BindingResult result,
                                       @PathVariable Long id) {
        if (result.hasErrors()) {
            return "admin/arbitroForm";
        }
        arbitro.setId(id);
        arbitroService.save(arbitro);
        return "redirect:/admin/arbitri";
    }

    @PostMapping("/admin/eliminaArbitro/{id}")
    public String eliminaArbitro(@PathVariable Long id) {
        arbitroService.deleteById(id);
        return "redirect:/admin/arbitri";
    }
}