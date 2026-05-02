package com.pendu.controller;

import com.pendu.model.Joueur;
import com.pendu.service.PenduService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {

    @Autowired
    private PenduService penduService;

    @GetMapping("/")
    public String accueil(Model model) {
        model.addAttribute("classement", penduService.getClassement());
        return "index";
    }

    @PostMapping("/connexion")
    public String connexion(@RequestParam("nom") String nom, HttpSession session) {
        if (nom == null || nom.trim().isEmpty()) return "redirect:/";
        Joueur joueur = penduService.getOuCreerJoueur(nom.trim());
        session.setAttribute("joueur", joueur);
        return "redirect:/menu";
    }

    @GetMapping("/menu")
    public String menu(HttpSession session, Model model) {
        Joueur joueur = (Joueur) session.getAttribute("joueur");
        if (joueur == null) return "redirect:/";
        model.addAttribute("joueur", joueur);
        return "menu";
    }

    @GetMapping("/deconnexion")
    public String deconnexion(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @GetMapping("/classement")
    public String classement(Model model) {
        model.addAttribute("classement", penduService.getClassement());
        return "classement";
    }
}
